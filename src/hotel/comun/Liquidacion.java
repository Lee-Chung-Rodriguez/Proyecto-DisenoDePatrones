package hotel.comun;

/** Importes de una estadía: subtotal, IGV y total (redondeados a céntimos). */
public class Liquidacion {

    private final double subtotal;
    private final double igv;
    private final double total;

    public Liquidacion(double subtotal, double igv, double total) {
        this.subtotal = subtotal;
        this.igv = igv;
        this.total = total;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getIgv() {
        return igv;
    }

    public double getTotal() {
        return total;
    }
}
