package edu.ucab.app.model;

import edu.ucab.app.exception.DatoInvalidoException;

/**
 * Base de todo lo que el sistema identifica con un código único:
 * clientes, productos y pedidos.
 * Guarda el identificador y define la igualdad entre entidades por ese código.
 */
public abstract class Entidad {

    private final String id;

    protected Entidad(String id) throws DatoInvalidoException {
        if (id == null || id.isBlank()) {
            throw new DatoInvalidoException("El identificador no puede estar vacío");
        }
        this.id = id.trim();
    }

    public String getId() {
        return id;
    }

    // Dos entidades del mismo tipo son iguales si tienen el mismo identificador
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Entidad otra = (Entidad) obj;
        return id.equals(otra.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
