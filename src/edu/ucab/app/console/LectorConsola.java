package edu.ucab.app.console;

import java.util.Scanner;

/**
 * Lee datos escritos por el usuario. Si se espera un número y se escribe
 * otra cosa, vuelve a pedirlo en lugar de detener el programa.
 */
public class LectorConsola {

    private final Scanner scanner;

    public LectorConsola(Scanner scanner) {
        this.scanner = scanner;
    }

    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    public int leerEntero(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número entero.");
            }
        }
    }

    public double leerDecimal(String mensaje) {
        while (true) {
            // Se acepta tanto 2.50 como 2,50
            String texto = leerTexto(mensaje).replace(',', '.');
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número (por ejemplo 12.50).");
            }
        }
    }
}
