package edu.ucab.app.exception;

/**
 * Base de todos los errores de las reglas del negocio.
 * Es una excepción verificada (checked): quien llame a una operación que puede
 * fallar está obligado a manejar el error o a declararlo con throws.
 */
public class SistemaPedidosException extends Exception {

    public SistemaPedidosException(String mensaje) {
        super(mensaje);
    }
}
