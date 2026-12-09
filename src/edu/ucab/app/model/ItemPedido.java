package edu.ucab.app.model;

import edu.ucab.app.exception.DatoInvalidoException;

/**
 * Línea de un pedido: un producto y la cantidad solicitada.
 */
public class ItemPedido {

    private final Producto producto;
    private final int cantidad;

    public ItemPedido(Producto producto, int cantidad) throws DatoInvalidoException {
        if (producto == null) {
            throw new DatoInvalidoException("Debe indicar un producto");
        }
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad debe ser mayor que cero");
        }
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double calcularSubtotal() {
        return producto.getPrecio() * cantidad;
    }
}
