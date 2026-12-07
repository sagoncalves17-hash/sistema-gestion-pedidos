package edu.ucab.app.exception;

/**
 * Se intentó registrar algo con un identificador que ya existe.
 */
public class IdentificadorDuplicadoException extends SistemaPedidosException {

    public IdentificadorDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
