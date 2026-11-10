package hotel.seguridad;

import java.util.HashMap;
import java.util.Map;

/** Usuarios de prueba en memoria, para ejecutar sin base de datos: admin/admin123 y recepcion/recepcion123. */
public class UsuarioRepositoryMemoria implements UsuarioRepository {

    private final Map<String, String[]> usuarios = new HashMap<>();

    public UsuarioRepositoryMemoria() {
        usuarios.put("admin", new String[]{ClaveHash.sha256("admin123"), "Administrador", "ADMIN"});
        usuarios.put("recepcion", new String[]{ClaveHash.sha256("recepcion123"), "Recepcionista", "RECEPCION"});
    }

    @Override
    public Usuario validar(String usuario, String clave) {
        String[] datos = usuario == null ? null : usuarios.get(usuario);
        if (datos == null || !datos[0].equals(ClaveHash.sha256(clave))) {
            return null;
        }
        return new Usuario(usuario, datos[1], datos[2]);
    }
}
