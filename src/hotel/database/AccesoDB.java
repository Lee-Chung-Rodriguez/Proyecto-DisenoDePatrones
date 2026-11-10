package hotel.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Conexión a MySQL. Ajustar USUARIO y CLAVE antes de ejecutar. */
public class AccesoDB {

    private static final String URL = "jdbc:mysql://localhost:3306/hotel_hospedaje";
    private static final String USUARIO = "root";
    private static final String CLAVE = "tu_clave";

    public static Connection getConnection() throws SQLException, ClassNotFoundException {

        Connection cn;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            cn = DriverManager.getConnection(URL, USUARIO, CLAVE);

            return cn;

        } catch (ClassNotFoundException | SQLException e) {
            throw e;
        }
    }
}
