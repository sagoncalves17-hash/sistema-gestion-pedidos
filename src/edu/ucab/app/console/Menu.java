package edu.ucab.app.console;

import edu.ucab.app.exception.DatoInvalidoException;
import edu.ucab.app.exception.EntidadNoEncontradaException;
import edu.ucab.app.exception.SistemaPedidosException;

/**
 * Comportamiento común de todos los menús: mostrar las opciones, leer la elegida
 * y manejar los errores sin cerrar el programa.
 * Cada menú concreto solo define sus opciones y lo que hace cada una.
 */
public abstract class Menu {

    private final String titulo;
    protected final LectorConsola lector;

    protected Menu(String titulo, LectorConsola lector) {
        this.titulo = titulo;
        this.lector = lector;
    }

    public void mostrar() {
        boolean activo = true;
        while (activo) {
            System.out.println();
            System.out.println("===== " + titulo + " =====");
            imprimirOpciones();
            System.out.println("0. " + textoOpcionSalida());
            int opcion = lector.leerEntero("Seleccione una opción: ");
            if (opcion == 0) {
                activo = false;
            } else {
                ejecutarConManejoDeErrores(opcion);
            }
        }
    }

    // Un error cancela solo la operación actual: el menú sigue funcionando.
    // Se atrapan primero las excepciones específicas y al final la general.
    private void ejecutarConManejoDeErrores(int opcion) {
        try {
            ejecutarOpcion(opcion);
        } catch (EntidadNoEncontradaException e) {
            System.out.println("Error (no encontrado): " + e.getMessage());
        } catch (DatoInvalidoException e) {
            System.out.println("Error (dato inválido): " + e.getMessage());
        } catch (SistemaPedidosException e) {
            System.out.println("Error (operación rechazada): " + e.getMessage());
        }
    }

    protected String textoOpcionSalida() {
        return "Volver";
    }

    protected abstract void imprimirOpciones();

    protected abstract void ejecutarOpcion(int opcion) throws SistemaPedidosException;
}
