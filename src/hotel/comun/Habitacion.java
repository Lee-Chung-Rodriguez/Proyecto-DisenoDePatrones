package hotel.comun;

/** Base de todas las habitaciones; exige precio base > 0 y capacidad >= 1. */
public abstract class Habitacion {

    private final String codigo;
    private final String tipo;
    private final int piso;
    private final int capacidad;
    private final double precioBase;
    private String estado = "LIBRE";

    protected Habitacion(String codigo, String tipo, int piso, int capacidad, double precioBase) {
        this(codigo, tipo, piso, capacidad, precioBase, "LIBRE");
    }

    protected Habitacion(String codigo, String tipo, int piso, int capacidad, double precioBase, String estado) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la habitación es obligatorio.");
        }
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("El tipo de la habitación es obligatorio.");
        }
        if (piso < 1) {
            throw new IllegalArgumentException("El piso debe ser mayor o igual a 1.");
        }
        if (capacidad < 1) {
            throw new IllegalArgumentException("La capacidad debe ser mayor o igual a 1.");
        }
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor a 0.");
        }
        this.codigo = codigo;
        this.tipo = tipo;
        this.piso = piso;
        this.capacidad = capacidad;
        this.precioBase = precioBase;
        this.estado = (estado != null && !estado.isBlank()) ? estado.toUpperCase().trim() : "LIBRE";
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTipo() {
        return tipo;
    }

    public int getPiso() {
        return piso;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public String getEstado() {
        return (estado != null) ? estado : "LIBRE";
    }

    public void setEstado(String estado) {
        this.estado = (estado != null && !estado.isBlank()) ? estado.toUpperCase().trim() : "LIBRE";
    }

    @Override
    public String toString() {
        return tipo + " " + codigo + " (piso " + piso + ", capacidad " + capacidad
                + ", S/ " + String.format("%.2f", precioBase) + " por noche)";
    }
}
