package edu.ucab.app.model;

import edu.ucab.app.exception.DatoInvalidoException;

/**
 * Cliente de la empresa. Se identifica por su cédula o RIF.
 */
public class Cliente extends Entidad {

    private final String nombre;
    private final String telefono;

    public Cliente(String id, String nombre, String telefono) throws DatoInvalidoException {
        super(id);
        if (nombre == null || nombre.isBlank()) {
            throw new DatoInvalidoException("El nombre del cliente no puede estar vacío");
        }
        this.nombre = nombre.trim();
        this.telefono = (telefono == null) ? "" : telefono.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    @Override
    public String toString() {
        String texto = getId() + " - " + nombre;
        if (!telefono.isEmpty()) {
            texto += " (Tel. " + telefono + ")";
        }
        return texto;
    }
}
