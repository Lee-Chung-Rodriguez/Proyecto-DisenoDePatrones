package hotel.decorator;

import hotel.comun.Reserva;

/** Decorator (ConcreteComponent): la estadía base; costo = precio base de la habitación por las noches. */
public class EstadiaBasica implements ServicioHospedaje {

    private final Reserva reserva;

    public EstadiaBasica(Reserva reserva) {
        if (reserva == null) {
            throw new IllegalArgumentException("La reserva es obligatoria.");
        }
        this.reserva = reserva;
    }

    @Override
    public String getDescripcion() {
        return "Estadía " + reserva.getHabitacion().getTipo() + " " + reserva.getHabitacion().getCodigo()
                + " (" + reserva.getNumeroNoches() + " noches)";
    }

    @Override
    public double getCosto() {
        return reserva.getHabitacion().getPrecioBase() * reserva.getNumeroNoches();
    }
}
