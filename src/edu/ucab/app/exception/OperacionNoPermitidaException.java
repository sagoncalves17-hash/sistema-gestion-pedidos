package edu.ucab.app.exception;

/**
 * La operación no está permitida en el estado actual del pedido
 * (por ejemplo, modificar un pedido confirmado o cancelar uno procesado).
 */
public class OperacionNoPermitidaException extends PedidoException {

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
