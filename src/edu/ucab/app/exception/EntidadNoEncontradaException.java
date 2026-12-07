package edu.ucab.app.exception;

/**
 * Se buscó un registro que no existe. Agrupa los casos de cliente, producto y pedido.
 */
public class EntidadNoEncontradaException extends SistemaPedidosException {

    public EntidadNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}
