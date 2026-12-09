package edu.ucab.app.exception;

/**
 * Se intentó agregar a un pedido un producto que ya forma parte de él.
 */
public class ProductoRepetidoException extends PedidoException {

    public ProductoRepetidoException(String mensaje) {
        super(mensaje);
    }
}
