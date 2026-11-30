package hotel.adapter;

/**
 * Adapter (Adaptee): pasarela de tarjeta externa simulada; no se modifica.
 * Cobra en céntimos y responde con un código entero: 0 aprobado, 1 rechazada, 2 token inválido, 3 monto inválido.
 * Un token que empieza con "RECHAZADA" simula una tarjeta rechazada.
 */
public class PasarelaTarjetaExterna {

    public int cobrarEnCentimos(String token, long centimos) {
        if (token == null || token.isBlank()) {
            return 2;
        }
        if (centimos <= 0) {
            return 3;
        }
        if (token.startsWith("RECHAZADA")) {
            return 1;
        }
        return 0;
    }
}
