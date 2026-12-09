package edu.ucab.app.model;

/**
 * Estados por los que pasa un pedido:
 * CREADO -> CONFIRMADO -> PROCESADO, o bien CREADO -> CANCELADO.
 * Cada estado conoce sus propias reglas: si permite cambios y a qué estados puede pasar.
 */
public enum EstadoPedido {
    CREADO,
    CONFIRMADO,
    PROCESADO,
    CANCELADO;

    // Solo un pedido recién creado puede cambiar sus productos o su modalidad de entrega
    public boolean permiteModificaciones() {
        return this == CREADO;
    }

    public boolean puedeCambiarA(EstadoPedido destino) {
        switch (this) {
            case CREADO:
                return destino == CONFIRMADO || destino == CANCELADO;
            case CONFIRMADO:
                return destino == PROCESADO;
            default:
                return false; // PROCESADO y CANCELADO son estados finales
        }
    }
}
