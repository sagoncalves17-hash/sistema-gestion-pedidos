package edu.ucab.app.exception;

/**
 * Base de las reglas del pedido que se incumplen: producto repetido,
 * producto ausente, operación no permitida por el estado, etc.
 */
public class PedidoException extends SistemaPedidosException {

    public PedidoException(String mensaje) {
        super(mensaje);
    }
}
