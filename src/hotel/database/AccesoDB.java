package hotel.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Acceso a la base de datos MySQL del hotel (mismo esquema que AccesoDB de AppEmpresa).
 * Antes de ejecutar, ajustar USUARIO y CLAVE a los de tu servidor MySQL.
 */
public class AccesoDB {

    private static final String URL = "jdbc:mysql://localhost:3306/hotel_hospedaje";
    private static final String USUARIO = "root";
    private static final String CLAVE = "tu_clave";

    public static Connection getConnection() throws SQLException, ClassNotFoundException {

        Connection cn;

        try {
            // Cargar el driver de MySQL en memoria
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Obtener objeto de conexión
            cn = DriverManager.getConnection(URL, USUARIO, CLAVE);

            return cn;

        } catch (ClassNotFoundException | SQLException e) {
            throw e;
        }
    }
}
