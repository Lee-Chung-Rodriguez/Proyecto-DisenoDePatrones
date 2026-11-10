package hotel.solid.srp;

import hotel.comun.Cliente;
import hotel.solid.isp.CheckIn;
import hotel.solid.isp.CheckOut;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * SRP: Recepcion solo gestiona la estadía (ingreso y salida de huéspedes);
 * la facturación es responsabilidad de Caja.
 */
public class Recepcion implements CheckIn, CheckOut {

    private final Set<String> huespedesAlojados = new LinkedHashSet<>();

    @Override
    public void registrarEntrada(Cliente c) {
        if (c == null) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        if (!huespedesAlojados.add(c.getId())) {
            throw new IllegalStateException(c.getNombre() + " ya registró su entrada.");
        }
    }

    @Override
    public void registrarSalida(Cliente c) {
        if (c == null) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        if (!huespedesAlojados.remove(c.getId())) {
            throw new IllegalStateException(c.getNombre() + " no tiene una entrada registrada.");
        }
    }

    public boolean estaAlojado(Cliente c) {
        return c != null && huespedesAlojados.contains(c.getId());
    }
}
