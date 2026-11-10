package hotel.database;

import java.sql.Connection;

/** Ejecutar esta clase (Run File) para comprobar que la conexión a MySQL funciona. */
public class PruebaConexion {

    public static void main(String[] args) {

        try {
            Connection cn = AccesoDB.getConnection();

            System.out.println("Conexion exitosa con MySQL");

            cn.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
