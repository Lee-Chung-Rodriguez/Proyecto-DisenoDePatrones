package hotel.builder;

import hotel.comun.Cliente;

/** Builder para empresas; exige cliente corporativo y, sin solicitud, indica facturación a la empresa. */
public class ReservaBuilderCorporativo extends ReservaBuilderBase {

    public static final String SOLICITUD_POR_DEFECTO = "Facturación a nombre de la empresa";

    @Override
    protected void validarCliente(Cliente c) {
        if (!c.esCorporativo()) {
            throw new IllegalStateException(c.getNombre()
                    + " no es un cliente corporativo; use ReservaBuilderIndividual.");
        }
    }

    @Override
    protected String solicitudFinal(String solicitud) {
        return solicitud == null || solicitud.isBlank() ? SOLICITUD_POR_DEFECTO : solicitud;
    }
}
