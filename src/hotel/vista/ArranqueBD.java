package hotel.vista;

import hotel.database.AccesoDB;
import hotel.database.ErrorPersistencia;
import java.awt.Component;
import javax.swing.JOptionPane;

/**
 * Comprobación de MySQL al iniciar y ante fallos: informa el problema y deja elegir entre reintentar o cerrar.
 * No existe un modo alternativo sin base de datos.
 */
final class ArranqueBD {

    private ArranqueBD() {
    }

    /** @return true cuando MySQL responde; false si el usuario decide cerrar la aplicación. */
    static boolean asegurarConexion(Component padre) {
        while (true) {
            try {
                AccesoDB.verificar();
                return true;
            } catch (ErrorPersistencia e) {
                if (!preguntarReintento(padre, e.getMessage())) {
                    return false;
                }
            }
        }
    }

    /** Muestra el error de MySQL; true = Reintentar, false = Cerrar el sistema. */
    static boolean preguntarReintento(Component padre, String mensaje) {
        Object[] opciones = {"Reintentar", "Cerrar el sistema"};
        int r = JOptionPane.showOptionDialog(padre, mensaje, "Base de datos MySQL no disponible",
                JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE, null, opciones, opciones[0]);
        return r == 0;
    }
}
