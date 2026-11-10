package hotel.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Las claves se guardan como SHA-256 en hexadecimal, nunca en texto plano. */
public final class ClaveHash {

    private ClaveHash() {
    }

    public static String sha256(String clave) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((clave == null ? "" : clave).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
