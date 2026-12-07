package edu.ucab.app.console;

import edu.ucab.app.service.ClienteService;
import edu.ucab.app.service.ProductoService;

import java.util.Scanner;

/**
 * Punto de entrada: crea los servicios y arranca el menú principal.
 */
public class Main {

    public static void main(String[] args) {
        ClienteService clienteService = new ClienteService();
        ProductoService productoService = new ProductoService();

        System.out.println("Sistema de Gestión de Pedidos y Entregas");

        // try-with-resources: el Scanner se cierra solo al terminar
        try (Scanner scanner = new Scanner(System.in)) {
            LectorConsola lector = new LectorConsola(scanner);
            MenuPrincipal menu = new MenuPrincipal(lector, clienteService, productoService);
            menu.mostrar();
        }
        System.out.println("Hasta luego.");
    }
}
