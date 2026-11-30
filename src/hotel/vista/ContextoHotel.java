package hotel.vista;

import hotel.adapter.BilleteraDigitalAdapter;
import hotel.adapter.BilleteraDigitalExterna;
import hotel.adapter.PasarelaTarjetaAdapter;
import hotel.adapter.PasarelaTarjetaExterna;
import hotel.adapter.ServicioCobros;
import hotel.builder.DirectorReservas;
import hotel.builder.ReservaBuilderIndividual;
import hotel.comun.Habitacion;
import hotel.composite.AreaHotel;
import hotel.composite.ComponenteHotel;
import hotel.composite.NodoHabitacion;
import hotel.facade.HotelFacade;
import hotel.prototype.CatalogoPaquetes;
import hotel.repositorio.CategoriaRepositorio;
import hotel.repositorio.ClienteRepositorio;
import hotel.repositorio.HabitacionRepositorio;
import hotel.repositorio.PagoRepositorio;
import hotel.repositorio.PaqueteRepositorio;
import hotel.repositorio.ServicioRepositorio;
import hotel.seguridad.Permiso;
import hotel.seguridad.Usuario;
import hotel.seguridad.UsuarioAdminRepository;
import hotel.singleton.ConfiguracionHotel;
import hotel.solid.dip.GestorReservas;
import hotel.solid.dip.ReservaRepository;
import hotel.solid.dip.ReservaRepositorySQL;
import hotel.solid.ocp.CalculadoraTarifa;
import hotel.solid.srp.Caja;
import hotel.solid.srp.Recepcion;
import java.util.ArrayList;
import java.util.List;

/**
 * Raíz de composición de la sesión: crea los repositorios MySQL (todos con el usuario autenticado, que valida sus
 * permisos), los servicios y la fachada, y los comparte con los paneles. No guarda datos persistentes propios:
 * la lista de habitaciones y el Composite son una vista que se vuelve a construir desde MySQL.
 */
public class ContextoHotel {

    public static final String MEDIO_TARJETA = "Tarjeta";
    public static final String MEDIO_BILLETERA = "Billetera digital";

    private final Usuario usuario;
    private final HabitacionRepositorio habitacionRepo;
    private final ClienteRepositorio clienteRepo;
    private final ServicioRepositorio servicioRepo;
    private final PagoRepositorio pagoRepo;
    private final CategoriaRepositorio categoriaRepo;
    private final UsuarioAdminRepository usuarioAdminRepo;
    private final HotelFacade fachada;
    private final ServicioCobros servicioCobros;
    private final CalculadoraTarifa calculadoraTarifa;
    private final Caja caja;
    private final CatalogoPaquetes catalogoPaquetes;
    private final List<Habitacion> habitaciones = new ArrayList<>();
    private AreaHotel hotel = new AreaHotel("Hotel");

    private ContextoHotel(Usuario usuario) {
        this.usuario = usuario;
        this.habitacionRepo = new HabitacionRepositorio(usuario);
        this.clienteRepo = new ClienteRepositorio(usuario);
        this.servicioRepo = new ServicioRepositorio(usuario);
        this.pagoRepo = new PagoRepositorio(usuario);
        this.categoriaRepo = new CategoriaRepositorio(usuario);
        this.usuarioAdminRepo = new UsuarioAdminRepository(usuario);
        this.catalogoPaquetes = new CatalogoPaquetes(new PaqueteRepositorio(usuario));
        ReservaRepository repo = new ReservaRepositorySQL(usuario, clienteRepo);
        this.caja = new Caja(pagoRepo);
        this.calculadoraTarifa = new CalculadoraTarifa();
        this.servicioCobros = new ServicioCobros(
                new PasarelaTarjetaAdapter(new PasarelaTarjetaExterna(), "TOK-DEMO-0001"));
        this.fachada = new HotelFacade(new GestorReservas(repo), new Recepcion(repo), caja, calculadoraTarifa,
                servicioCobros, new DirectorReservas(new ReservaBuilderIndividual()), servicioRepo);
    }

    /** Contexto sin permisos ni acceso a datos, solo para la vista previa del GUI Builder de NetBeans. */
    public static ContextoHotel paraDisenador() {
        return new ContextoHotel(new Usuario(0, "disenador", "Vista previa", "SIN_ROL", List.of()));
    }

    /** Crea el contexto de la sesión y carga desde MySQL lo que el perfil puede ver; lanza ErrorPersistencia si falla. */
    public static ContextoHotel crear(Usuario usuario) {
        ContextoHotel ctx = new ContextoHotel(usuario);
        ConfiguracionHotel.getInstancia().recargar();
        if (usuario.tiene(Permiso.HABITACION_VER)) {
            ctx.recargarHabitaciones();
        }
        if (usuario.tiene(Permiso.PAQUETE_VER)) {
            ctx.catalogoPaquetes.recargar();
        }
        return ctx;
    }

    /** Vuelve a leer las habitaciones de MySQL y reconstruye la estructura del hotel (Composite: hotel > pisos > habitaciones). */
    public void recargarHabitaciones() {
        List<Habitacion> actuales = habitacionRepo.listar();
        habitaciones.clear();
        habitaciones.addAll(actuales);
        hotel = new AreaHotel(ConfiguracionHotel.getInstancia().getNombreHotel());
        for (Habitacion h : habitaciones) {
            areaDePiso(h.getPiso()).agregar(new NodoHabitacion(h));
        }
    }

    /** Registra la habitación en MySQL (Factory Method valida el tipo y el código) y refresca la vista. */
    public Habitacion registrarHabitacion(String tipo, String codigo, int piso, double tarifa) {
        Habitacion h = habitacionRepo.crear(tipo, codigo, piso, tarifa);
        recargarHabitaciones();
        return h;
    }

    private AreaHotel areaDePiso(int piso) {
        String nombre = "Piso " + piso;
        for (ComponenteHotel c : hotel.getHijos()) {
            if (c instanceof AreaHotel && c.getNombre().equals(nombre)) {
                return (AreaHotel) c;
            }
        }
        AreaHotel area = new AreaHotel(nombre);
        hotel.agregar(area);
        return area;
    }

    /** Cambia el medio de pago activo: "Tarjeta" (dato = token) o "Billetera digital" (dato = celular). */
    public void seleccionarMedioPago(String medio, String dato) {
        if (MEDIO_TARJETA.equals(medio)) {
            servicioCobros.setProcesador(new PasarelaTarjetaAdapter(new PasarelaTarjetaExterna(), dato));
        } else if (MEDIO_BILLETERA.equals(medio)) {
            servicioCobros.setProcesador(new BilleteraDigitalAdapter(new BilleteraDigitalExterna(), dato));
        } else {
            throw new IllegalArgumentException("Medio de pago desconocido: " + medio);
        }
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public HotelFacade getFachada() {
        return fachada;
    }

    public ServicioCobros getServicioCobros() {
        return servicioCobros;
    }

    public CalculadoraTarifa getCalculadoraTarifa() {
        return calculadoraTarifa;
    }

    public Caja getCaja() {
        return caja;
    }

    public CatalogoPaquetes getCatalogoPaquetes() {
        return catalogoPaquetes;
    }

    public HabitacionRepositorio getHabitacionRepo() {
        return habitacionRepo;
    }

    public ClienteRepositorio getClienteRepo() {
        return clienteRepo;
    }

    public ServicioRepositorio getServicioRepo() {
        return servicioRepo;
    }

    public PagoRepositorio getPagoRepo() {
        return pagoRepo;
    }

    public CategoriaRepositorio getCategoriaRepo() {
        return categoriaRepo;
    }

    public UsuarioAdminRepository getUsuarioAdminRepo() {
        return usuarioAdminRepo;
    }

    public AreaHotel getHotel() {
        return hotel;
    }

    /** Habitaciones leídas de MySQL en la última recarga (vista de solo lectura para tarjetas y listas). */
    public List<Habitacion> getHabitaciones() {
        return habitaciones;
    }
}
