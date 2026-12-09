package edu.ucab.app.model;

/**
 * Estados por los que pasa un pedido:
 * CREADO -> CONFIRMADO -> PROCESADO, o bien CREADO -> CANCELADO.
 */
public enum EstadoPedido {
    CREADO,
    CONFIRMADO,
    PROCESADO,
    CANCELADO
}
