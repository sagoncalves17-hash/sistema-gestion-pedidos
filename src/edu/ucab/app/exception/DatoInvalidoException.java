package edu.ucab.app.exception;

/**
 * Un dato no cumple las reglas: identificador vacío, precio o cantidad no válidos, etc.
 */
public class DatoInvalidoException extends SistemaPedidosException {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
