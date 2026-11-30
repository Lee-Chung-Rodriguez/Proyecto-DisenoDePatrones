package hotel.builder;

import hotel.comun.Cliente;

/** Builder para clientes particulares; rechaza clientes corporativos. */
public class ReservaBuilderIndividual extends ReservaBuilderBase {

    @Override
    protected void validarCliente(Cliente c) {
        if (c.esCorporativo()) {
            throw new IllegalStateException(c.getNombre()
                    + " es un cliente corporativo; use ReservaBuilderCorporativo.");
        }
    }

    @Override
    protected String solicitudFinal(String solicitud) {
        return solicitud;
    }
}
