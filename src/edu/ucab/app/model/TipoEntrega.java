package edu.ucab.app.model;

/**
 * Modalidades de entrega que ofrece la empresa.
 */
public enum TipoEntrega {
    RETIRO_EN_ESTABLECIMIENTO("Retiro en establecimiento", "sin costo adicional"),
    ESTANDAR("Entrega estándar", "5.00 fijo"),
    EXPRESS("Entrega express", "10.00 + 5% del subtotal");

    private final String nombre;
    private final String descripcionCosto;

    TipoEntrega(String nombre, String descripcionCosto) {
        this.nombre = nombre;
        this.descripcionCosto = descripcionCosto;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcionCosto() {
        return descripcionCosto;
    }
}
