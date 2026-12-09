package edu.ucab.app.exception;

/**
 * Se intentó confirmar un pedido que no tiene productos.
 */
public class PedidoVacioException extends PedidoException {

    public PedidoVacioException(String mensaje) {
        super(mensaje);
    }
}
