package edu.ucab.app.exception;

/**
 * Se intentó confirmar un pedido sin haber elegido su modalidad de entrega.
 */
public class ModalidadNoSeleccionadaException extends PedidoException {

    public ModalidadNoSeleccionadaException(String mensaje) {
        super(mensaje);
    }
}
