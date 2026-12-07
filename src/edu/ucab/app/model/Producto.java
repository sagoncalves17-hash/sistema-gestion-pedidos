package edu.ucab.app.model;

import edu.ucab.app.exception.DatoInvalidoException;

import java.util.Locale;

/**
 * Producto que vende la empresa y que puede formar parte de los pedidos.
 */
public class Producto extends Entidad {

    private final String descripcion;
    private final double precio;

    public Producto(String id, String descripcion, double precio) throws DatoInvalidoException {
        super(id);
        if (descripcion == null || descripcion.isBlank()) {
            throw new DatoInvalidoException("La descripción del producto no puede estar vacía");
        }
        if (precio <= 0) {
            throw new DatoInvalidoException("El precio debe ser mayor que cero");
        }
        this.descripcion = descripcion.trim();
        this.precio = precio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s - %s | Precio: %.2f", getId(), descripcion, precio);
    }
}
