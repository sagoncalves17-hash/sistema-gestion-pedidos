package edu.ucab.app.exception;

/**
 * Se intentó eliminar de un pedido un producto que no está en él.
 */
public class ProductoNoEnPedidoException extends PedidoException {

    public ProductoNoEnPedidoException(String mensaje) {
        super(mensaje);
    }
}
