package hotel.solid.isp;

import hotel.comun.Cliente;

/** ISP: interfaz pequeña, solo el ingreso del huésped. */
public interface CheckIn {

    void registrarEntrada(Cliente c);
}
