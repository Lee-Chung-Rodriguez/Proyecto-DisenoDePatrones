package hotel.vista;

import hotel.adapter.BilleteraDigitalAdapter;
import hotel.adapter.BilleteraDigitalExterna;
import hotel.adapter.PasarelaTarjetaAdapter;
import hotel.adapter.PasarelaTarjetaExterna;
import hotel.adapter.ServicioCobros;
import hotel.builder.DirectorReservas;
import hotel.builder.ReservaBuilderIndividual;
import hotel.comun.Habitacion;
import hotel.comun.HabitacionFamiliar;
import hotel.comun.HabitacionSimple;
import hotel.comun.Reserva;
import hotel.comun.Suite;
import hotel.composite.AreaHotel;
import hotel.composite.ComponenteHotel;
import hotel.composite.NodoHabitacion;
import hotel.facade.HotelFacade;
import hotel.factory.HabitacionFactory;
import hotel.factory.HabitacionFamiliarFactory;
import hotel.factory.HabitacionSimpleFactory;
import hotel.factory.SuiteFactory;
import hotel.prototype.CatalogoPaquetes;
import hotel.seguridad.Usuario;
import hotel.singleton.ConfiguracionHotel;
import hotel.solid.dip.GestorReservas;
import hotel.solid.dip.ReservaRepository;
import hotel.solid.dip.ReservaRepositoryMongo;
import hotel.solid.dip.ReservaRepositorySQL;
import hotel.solid.ocp.CalculadoraTarifa;
import hotel.solid.srp.Caja;
import hotel.solid.srp.Recepcion;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Raíz de composición: crea los objetos del sistema, los conecta y los comparte con los paneles. */
public class ContextoHotel {

    private final Usuario usuario;
    private final boolean mysql;
    private final HotelFacade fachada;
    private final ServicioCobros servicioCobros;
    private final CalculadoraTarifa calculadoraTarifa;
    private final Caja caja;
    private final CatalogoPaquetes catalogoPaquetes = new CatalogoPaquetes();
    private final AreaHotel hotel = new AreaHotel(ConfiguracionHotel.getInstancia().getNombreHotel());
    private final List<Habitacion> habitaciones = new ArrayList<>();
    private final List<Reserva> reservasSesion = new ArrayList<>();
    private final Map<String, HabitacionFactory> fabricas = new LinkedHashMap<>();

    private ContextoHotel(Usuario usuario, boolean mysql) {
        this.usuario = usuario;
        this.mysql = mysql;
        ReservaRepository repo = mysql ? new ReservaRepositorySQL() : new ReservaRepositoryMongo();
        Recepcion recepcion = new Recepcion();
        this.caja = new Caja();
        this.calculadoraTarifa = new CalculadoraTarifa();
        this.servicioCobros = new ServicioCobros(
                new PasarelaTarjetaAdapter(new PasarelaTarjetaExterna(), "TOK-DEMO-0001"));
        this.fachada = new HotelFacade(new GestorReservas(repo), recepcion, caja, calculadoraTarifa,
                servicioCobros, new DirectorReservas(new ReservaBuilderIndividual()));
        fabricas.put(HabitacionSimple.TIPO, new HabitacionSimpleFactory());
        fabricas.put(HabitacionFamiliar.TIPO, new HabitacionFamiliarFactory());
        fabricas.put(Suite.TIPO, new SuiteFactory());
    }

    /** Crea el contexto con habitaciones de ejemplo; mysql=false usa almacenamiento en memoria. */
    public static ContextoHotel crear(Usuario usuario, boolean mysql) {
        ContextoHotel ctx = new ContextoHotel(usuario, mysql);
        ctx.registrarHabitacion(HabitacionSimple.TIPO, "101", 1);
        ctx.registrarHabitacion(HabitacionSimple.TIPO, "102", 1);
        ctx.registrarHabitacion(HabitacionFamiliar.TIPO, "103", 1);
        ctx.registrarHabitacion(HabitacionFamiliar.TIPO, "201", 2);
        ctx.registrarHabitacion(Suite.TIPO, "202", 2);
        ctx.registrarHabitacion(Suite.TIPO, "301", 3);
        return ctx;
    }

    /** Crea la habitación con la fábrica de su tipo y la agrega al piso correspondiente (Composite). */
    public Habitacion registrarHabitacion(String tipo, String codigo, int piso) {
        HabitacionFactory fabrica = fabricas.get(tipo);
        if (fabrica == null) {
            throw new IllegalArgumentException("Tipo de habitación desconocido: " + tipo);
        }
        Habitacion h = fabrica.registrarHabitacion(codigo, piso);
        for (Habitacion existente : habitaciones) {
            if (existente.getCodigo().equals(h.getCodigo())) {
                throw new IllegalStateException("Ya existe la habitación " + h.getCodigo() + ".");
            }
        }
        habitaciones.add(h);
        areaDePiso(piso).agregar(new NodoHabitacion(h));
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

    public static final String MEDIO_TARJETA = "Tarjeta";
    public static final String MEDIO_BILLETERA = "Billetera digital";

    public Usuario getUsuario() {
        return usuario;
    }

    public String getModoDatos() {
        return mysql ? "MySQL" : "Memoria (simulado)";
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

    public AreaHotel getHotel() {
        return hotel;
    }

    public List<Habitacion> getHabitaciones() {
        return habitaciones;
    }

    public List<Reserva> getReservasSesion() {
        return reservasSesion;
    }

    public Set<String> getTiposHabitacion() {
        return fabricas.keySet();
    }
}
