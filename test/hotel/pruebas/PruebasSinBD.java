package hotel.pruebas;

import hotel.abstractfactory.Alojamiento;
import hotel.abstractfactory.ArmadorAlojamiento;
import hotel.abstractfactory.CategoriaConfig;
import hotel.abstractfactory.CategoriaEconomicaFactory;
import hotel.abstractfactory.CategoriaFamiliarFactory;
import hotel.abstractfactory.CategoriaPersonalizadaFactory;
import hotel.abstractfactory.CategoriaPremiumFactory;
import hotel.abstractfactory.FabricaCategorias;
import hotel.adapter.BilleteraDigitalAdapter;
import hotel.adapter.BilleteraDigitalExterna;
import hotel.adapter.PasarelaTarjetaAdapter;
import hotel.adapter.PasarelaTarjetaExterna;
import hotel.adapter.ServicioCobros;
import hotel.builder.DirectorReservas;
import hotel.builder.ReservaBuilderIndividual;
import hotel.comun.Cliente;
import hotel.comun.Habitacion;
import hotel.comun.Reserva;
import hotel.comun.ResultadoPago;
import hotel.composite.AreaHotel;
import hotel.composite.NodoHabitacion;
import hotel.database.AccesoDB;
import hotel.database.ErrorPersistencia;
import hotel.decorator.DesayunoDecorator;
import hotel.decorator.EstadiaBasica;
import hotel.decorator.ServicioExtraDecorator;
import hotel.decorator.ServicioHospedaje;
import hotel.decorator.SpaDecorator;
import hotel.factory.HabitacionFamiliarFactory;
import hotel.factory.HabitacionSimpleFactory;
import hotel.factory.SuiteFactory;
import hotel.prototype.PaqueteEstadia;
import hotel.seguridad.ClaveHash;
import hotel.seguridad.Permiso;
import hotel.seguridad.PermisoDenegadoException;
import hotel.seguridad.Usuario;
import hotel.seguridad.UsuarioRepositorySQL;
import hotel.solid.ocp.CalculadoraTarifa;
import hotel.solid.ocp.PrecioConvenioCorporativo;
import hotel.solid.ocp.PrecioPromocion;
import hotel.solid.ocp.PrecioTemporadaAlta;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pruebas que se pueden ejecutar SIN MySQL: seguridad, coherencia del script SQL con el código Java,
 * validaciones y comportamiento de los patrones. Las pruebas que necesitan MySQL están en docs/PRUEBAS_MYSQL.md.
 * Uso: java -cp build/classes:lib/* hotel.pruebas.PruebasSinBD [ruta/a/hotel_hospedaje.sql]
 */
public final class PruebasSinBD {

    private static int ok;
    private static int fallas;

    private static void check(String nombre, boolean condicion) {
        System.out.println((condicion ? "OK     " : "FALLA  ") + nombre);
        if (condicion) {
            ok++;
        } else {
            fallas++;
        }
    }

    private static boolean lanza(Class<? extends Throwable> tipo, Runnable r) {
        try {
            r.run();
            return false;
        } catch (Throwable t) {
            return tipo.isInstance(t);
        }
    }

    public static void main(String[] args) throws Exception {
        String ruta = args.length > 0 ? args[0] : "sql/hotel_hospedaje.sql";
        seguridad();
        scriptSql(Files.readString(Path.of(ruta)));
        patronesCreacionales();
        patronesEstructurales();
        System.out.println("\n" + ok + " correctas, " + fallas + " fallas");
        System.exit(fallas == 0 ? 0 : 1);
    }

    // ---------------------------------------------------------------- seguridad
    private static void seguridad() {
        System.out.println("== Seguridad");
        String h = ClaveHash.generar("Secreta#1");
        check("hash PBKDF2 con formato esperado", h.startsWith("pbkdf2_sha256$210000$") && h.split("\\$").length == 4);
        check("verifica clave correcta", ClaveHash.verificar("Secreta#1", h));
        check("rechaza clave incorrecta", !ClaveHash.verificar("secreta#1", h));
        check("misma clave, hashes distintos (sal)", !h.equals(ClaveHash.generar("Secreta#1")));
        check("rechaza hash mal formado o nulo", !ClaveHash.verificar("x", "basura") && !ClaveHash.verificar(null, h)
                && !ClaveHash.verificar("x", null));

        Usuario consulta = new Usuario(3, "consulta", "Consulta", "CONSULTA", List.of(Permiso.RESERVA_VER));
        check("Usuario.tiene distingue permisos", consulta.tiene(Permiso.RESERVA_VER) && !consulta.tiene(Permiso.RESERVA_CREAR));
        check("exigir lanza PermisoDenegadoException", lanza(PermisoDenegadoException.class, () -> consulta.exigir(Permiso.RESERVA_CREAR)));
        check("usuario sin permisos no puede nada", !new Usuario(4, "x", "X", "NADA", List.of()).tiene(Permiso.RESERVA_VER));

        // Sin configuración: error claro, nunca un modo alterno (si existe config/hotel.properties la prueba se omite)
        System.clearProperty("hotel.db.user");
        System.clearProperty("hotel.db.password");
        if (!Files.exists(Path.of("config/hotel.properties")) && System.getenv("HOTEL_DB_USER") == null) {
            check("sin configuración: ErrorPersistencia 'Falta configurar'", lanza(ErrorPersistencia.class, AccesoDB::getConnection));
        }
        System.setProperty("hotel.db.user", "x");
        System.setProperty("hotel.db.password", "y");
        System.setProperty("hotel.db.port", "1");
        check("login con MySQL caído lanza ErrorPersistencia (no entra por otra vía)",
                lanza(ErrorPersistencia.class, () -> new UsuarioRepositorySQL().validar("admin", "Admin2026!")));
    }

    // ---------------------------------------------------------------- SQL vs Java
    private static void scriptSql(String sql) {
        System.out.println("== Script SQL frente al código Java");
        Matcher m = Pattern.compile("'(pbkdf2_sha256\\$[^']+)'").matcher(sql);
        List<String> hashes = new ArrayList<>();
        while (m.find()) {
            hashes.add(m.group(1));
        }
        String[] claves = {"Admin2026!", "Recepcion2026!", "Consulta2026!"};
        check("el script trae 3 hashes de usuario", hashes.size() == 3);
        for (int i = 0; i < Math.min(3, hashes.size()); i++) {
            check("hash del script valida la clave de prueba " + (i + 1), ClaveHash.verificar(claves[i], hashes.get(i)));
        }
        int ini = sql.indexOf("INSERT IGNORE INTO permisos");
        String bloque = sql.substring(ini, sql.indexOf(';', ini));
        Matcher p = Pattern.compile("\\('([A-Z_]+)'").matcher(bloque);
        List<String> codigos = new ArrayList<>();
        while (p.find()) {
            codigos.add(p.group(1));
        }
        boolean todos = codigos.size() == Permiso.values().length;
        for (Permiso pe : Permiso.values()) {
            todos &= codigos.contains(pe.name());
        }
        check("los " + Permiso.values().length + " permisos del enum coinciden con la tabla permisos", todos);
        for (String sp : new String[]{"sp_Reserva_Crear", "sp_Reserva_Modificar", "sp_Reserva_Cancelar", "sp_Reserva_CheckIn",
            "sp_Reserva_CheckOut", "sp_Usuario_Autenticar", "sp_Usuario_Permisos", "sp_GenerarCorrelativo"}) {
            check("el script define " + sp, sql.contains("CREATE PROCEDURE " + sp));
        }
    }

    // ---------------------------------------------------------------- creacionales
    private static void patronesCreacionales() {
        System.out.println("== Patrones creacionales");
        Habitacion s = new SuiteFactory().crearHabitacion("S-1", 3);
        Habitacion f = new HabitacionFamiliarFactory().crearHabitacion("F-1", 2);
        Habitacion n = new HabitacionSimpleFactory().crearHabitacion("N-1", 1);
        check("Factory Method: Suite (cap. 3, S/ 450)", "Suite".equals(s.getTipo()) && s.getCapacidad() == 3 && s.getPrecioBase() == 450.0);
        check("Factory Method: Familiar (cap. 5, S/ 260)", "Familiar".equals(f.getTipo()) && f.getCapacidad() == 5 && f.getPrecioBase() == 260.0);
        check("Factory Method: Simple (cap. 2, S/ 120)", "Simple".equals(n.getTipo()) && n.getCapacidad() == 2 && n.getPrecioBase() == 120.0);
        Habitacion r = new SuiteFactory().reconstruirHabitacion("S-9", 4, 3, 500.0, "MANTENIMIENTO");
        check("Factory Method: reconstruir desde BD conserva tarifa y estado", r.getPrecioBase() == 500.0 && "MANTENIMIENTO".equals(r.getEstado()));

        CategoriaConfig eco = new CategoriaConfig(1, "Económica", "", "Simple", "BASICO", "NO_REEMBOLSABLE");
        CategoriaConfig fam = new CategoriaConfig(2, "Familiar", "", "Familiar", "FAMILIAR", "PARCIAL");
        CategoriaConfig pre = new CategoriaConfig(3, "Premium", "", "Suite", "PREMIUM", "FLEXIBLE");
        CategoriaConfig raro = new CategoriaConfig(4, "Mixta", "", "Suite", "BASICO", "PARCIAL");
        check("Abstract Factory: familias estándar", FabricaCategorias.para(eco) instanceof CategoriaEconomicaFactory
                && FabricaCategorias.para(fam) instanceof CategoriaFamiliarFactory
                && FabricaCategorias.para(pre) instanceof CategoriaPremiumFactory);
        check("Abstract Factory: categoría creada por el administrador usa fábrica personalizada",
                FabricaCategorias.para(raro) instanceof CategoriaPersonalizadaFactory);
        Alojamiento a = new ArmadorAlojamiento(FabricaCategorias.para(raro)).armar("X-1", 2);
        check("Abstract Factory: la categoría personalizada respeta tipo, kit y política",
                "Suite".equals(a.getHabitacion().getTipo()) && a.getKit() != null && a.getPolitica() != null);
        Alojamiento ap = new ArmadorAlojamiento(FabricaCategorias.para(pre)).armar("P-1", 3);
        check("Abstract Factory: política flexible no penaliza con anticipación suficiente",
                ap.getPolitica().calcularPenalidad(1000, 30) <= ap.getPolitica().calcularPenalidad(1000, 0));

        Cliente c = new Cliente("C001", "Ana Torres", false);
        LocalDate e = LocalDate.now().plusDays(1);
        Reserva res = new ReservaBuilderIndividual().conCliente(c).conHabitacion(n).conFechas(e, e.plusDays(2))
                .conHuespedes(2).conSolicitudEspecial("Piso alto").construir();
        check("Builder: reserva completa (2 noches, id provisional que asigna MySQL)",
                res.getNumeroNoches() == 2 && "PENDIENTE".equals(res.getId()));
        check("Builder: sin cliente no construye", lanza(RuntimeException.class,
                () -> new ReservaBuilderIndividual().conHabitacion(n).conFechas(e, e.plusDays(1)).construir()));
        check("Builder: salida anterior a la entrada se rechaza", lanza(RuntimeException.class,
                () -> new ReservaBuilderIndividual().conCliente(c).conHabitacion(n).conFechas(e, e.minusDays(1)).construir()));
        check("Builder: huéspedes sobre la capacidad se rechazan", lanza(RuntimeException.class,
                () -> new ReservaBuilderIndividual().conCliente(c).conHabitacion(n).conFechas(e, e.plusDays(1)).conHuespedes(9).construir()));
        Reserva rapida = new DirectorReservas(new ReservaBuilderIndividual()).reservaRapida(c, n, e, 3);
        check("Builder: Director arma una reserva rápida de 3 noches", rapida.getNumeroNoches() == 3);

        PaqueteEstadia base = new PaqueteEstadia("Luna de miel", "Suite", 3, 0.10);
        base.agregarServicio("Spa");
        PaqueteEstadia clon = base.clonar();
        clon.agregarServicio("Desayuno");
        clon.setNoches(5);
        check("Prototype: el clon es copia profunda; la plantilla no cambia",
                base.getServiciosIncluidos().size() == 1 && base.getNoches() == 3 && clon.getServiciosIncluidos().size() == 2);
        check("Prototype: validaciones (noches >= 1, descuento 0..1)",
                lanza(IllegalArgumentException.class, () -> clon.setNoches(0))
                && lanza(IllegalArgumentException.class, () -> clon.setDescuento(1.5)));
    }

    // ---------------------------------------------------------------- estructurales
    private static void patronesEstructurales() {
        System.out.println("== Patrones estructurales y SOLID");
        ResultadoPago ok1 = new PasarelaTarjetaAdapter(new PasarelaTarjetaExterna(), "TOK-1").pagar(100, "R1");
        ResultadoPago no1 = new PasarelaTarjetaAdapter(new PasarelaTarjetaExterna(), "RECHAZADA-1").pagar(100, "R1");
        check("Adapter tarjeta: aprueba y rechaza según la pasarela externa", ok1.isAprobado() && !no1.isAprobado());
        check("Adapter billetera: rechaza montos sobre S/ 2000",
                !new BilleteraDigitalAdapter(new BilleteraDigitalExterna(), "987654321").pagar(2500, "R1").isAprobado());
        ServicioCobros cobros = new ServicioCobros(new PasarelaTarjetaAdapter(new PasarelaTarjetaExterna(), "TOK-1"));
        check("Adapter: el medio activo se informa (TARJETA / BILLETERA)", "TARJETA".equals(cobros.getMedio()));
        cobros.setProcesador(new BilleteraDigitalAdapter(new BilleteraDigitalExterna(), "987654321"));
        check("Adapter: se cambia de medio sin tocar al cliente (ServicioCobros)", "BILLETERA".equals(cobros.getMedio()));

        Habitacion n = new HabitacionSimpleFactory().crearHabitacion("N-1", 1);
        Cliente c = new Cliente("C001", "Ana Torres", false);
        LocalDate e = LocalDate.now().plusDays(1);
        Reserva res = new DirectorReservas(new ReservaBuilderIndividual()).reservaRapida(c, n, e, 2);
        ServicioHospedaje s = new EstadiaBasica(res);
        double basico = s.getCosto();
        s = new SpaDecorator(new DesayunoDecorator(s, 30.0), 120.0);
        s = new ServicioExtraDecorator(s, "Masajes", 50.0);
        check("Decorator: suma costos de los servicios envueltos (precios vienen de la BD)", Math.abs(s.getCosto() - (basico + 200.0)) < 0.001);
        check("Decorator: la descripción acumula los servicios", s.getDescripcion().contains("Masajes"));
        check("Decorator: costo negativo se rechaza", lanza(IllegalArgumentException.class, () -> new ServicioExtraDecorator(new EstadiaBasica(res), "X", -1)));

        AreaHotel hotel = new AreaHotel("Hotel");
        AreaHotel piso1 = new AreaHotel("Piso 1");
        piso1.agregar(new NodoHabitacion(n));
        piso1.agregar(new NodoHabitacion(new SuiteFactory().crearHabitacion("S-1", 1)));
        hotel.agregar(piso1);
        check("Composite: cuenta habitaciones y suma aforo en forma recursiva",
                hotel.contarHabitaciones() == 2 && hotel.calcularCapacidad() == 5);
        check("Composite: ingreso potencial = suma de tarifas", Math.abs(hotel.calcularIngresoPotencial() - 570.0) < 0.001);
        check("Composite: un área no puede contenerse a sí misma", lanza(IllegalArgumentException.class, () -> hotel.agregar(hotel)));

        Habitacion h = new SuiteFactory().crearHabitacion("S-2", 2);
        CalculadoraTarifa calc = new CalculadoraTarifa();
        double base = calc.calcular(h, c);
        calc.setRegla(new PrecioTemporadaAlta());
        double alta = calc.calcular(h, c);
        calc.setRegla(new PrecioConvenioCorporativo());
        double conv = calc.calcular(h, new Cliente("C9", "Empresa", true));
        calc.setRegla(new PrecioPromocion());
        double promo = calc.calcular(h, c);
        check("OCP: tarifa base, temporada alta (+30 %), convenio y promoción",
                base == 450.0 && Math.abs(alta - 585.0) < 0.001 && conv < base && promo < base);
    }
}
