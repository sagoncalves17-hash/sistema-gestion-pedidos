package edu.ucab.app.console;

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

    // Un error cancela solo la operación actual: el menú sigue funcionando
    private void ejecutarConManejoDeErrores(int opcion) {
        try {
            ejecutarOpcion(opcion);
        } catch (SistemaPedidosException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    protected String textoOpcionSalida() {
        return "Volver";
    }

    protected abstract void imprimirOpciones();

    protected abstract void ejecutarOpcion(int opcion) throws SistemaPedidosException;
}
