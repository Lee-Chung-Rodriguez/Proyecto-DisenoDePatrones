package hotel.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Única fuente de la configuración de MySQL (servidor, puerto, base, usuario y clave).
 * Orden de búsqueda de cada valor: propiedad de sistema (-Dhotel.db.user=...), variable de entorno
 * (HOTEL_DB_USER...) y archivo config/hotel.properties. Ninguna credencial está escrita en el código.
 */
public final class ConfigBD {

    public static final String ARCHIVO = "config/hotel.properties";

    private final String host;
    private final int puerto;
    private final String baseDatos;
    private final String usuario;
    private final String clave;

    private ConfigBD(String host, int puerto, String baseDatos, String usuario, String clave) {
        this.host = host;
        this.puerto = puerto;
        this.baseDatos = baseDatos;
        this.usuario = usuario;
        this.clave = clave;
    }

    /** Lee la configuración vigente; se vuelve a leer en cada intento para permitir "Reintentar" tras corregirla. */
    public static ConfigBD cargar() {
        Properties archivo = leerArchivo();
        String usuario = valor("user", archivo, null);
        String clave = valor("password", archivo, null);
        if (usuario == null || clave == null) {
            throw new ErrorPersistencia("Falta configurar la conexión a MySQL.\n"
                    + "Copie config/hotel.properties.example a " + ARCHIVO + " y complete db.user y db.password\n"
                    + "(o defina HOTEL_DB_USER y HOTEL_DB_PASSWORD).");
        }
        String puertoTexto = valor("port", archivo, "3306");
        int puerto;
        try {
            puerto = Integer.parseInt(puertoTexto.trim());
        } catch (NumberFormatException e) {
            throw new ErrorPersistencia("El puerto de MySQL no es válido: " + puertoTexto);
        }
        return new ConfigBD(valor("host", archivo, "localhost").trim(), puerto,
                valor("name", archivo, "hotel_hospedaje").trim(), usuario.trim(), clave);
    }

    private static Properties leerArchivo() {
        Properties p = new Properties();
        Path ruta = Paths.get(ARCHIVO);
        if (Files.isReadable(ruta)) {
            try (InputStream in = Files.newInputStream(ruta)) {
                p.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new ErrorPersistencia("No se pudo leer " + ARCHIVO + ": " + e.getMessage(), e);
            }
        }
        return p;
    }

    private static String valor(String clave, Properties archivo, String defecto) {
        String sistema = System.getProperty("hotel.db." + clave);
        if (sistema != null) {
            return sistema;
        }
        String entorno = System.getenv("HOTEL_DB_" + clave.toUpperCase());
        if (entorno != null) {
            return entorno;
        }
        return archivo.getProperty("db." + clave, defecto);
    }

    public String getUrl() {
        return "jdbc:mysql://" + host + ":" + puerto + "/" + baseDatos
                + "?useUnicode=true&characterEncoding=UTF-8&connectTimeout=5000&allowPublicKeyRetrieval=true";
    }

    public String getUsuario() {
        return usuario;
    }

    String getClave() {
        return clave;
    }

    public String getBaseDatos() {
        return baseDatos;
    }

    /** Descripción sin la clave, apta para mensajes y registros. */
    @Override
    public String toString() {
        return usuario + "@" + host + ":" + puerto + "/" + baseDatos;
    }
}
