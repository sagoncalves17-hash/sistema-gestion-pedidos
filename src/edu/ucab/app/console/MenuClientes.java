package edu.ucab.app.console;

import edu.ucab.app.exception.SistemaPedidosException;
import edu.ucab.app.model.Cliente;
import edu.ucab.app.service.ClienteService;

import java.util.List;

/**
 * Menú para registrar y listar clientes.
 */
public class MenuClientes extends Menu {

    private final ClienteService clienteService;

    public MenuClientes(LectorConsola lector, ClienteService clienteService) {
        super("CLIENTES", lector);
        this.clienteService = clienteService;
    }

    @Override
    protected void imprimirOpciones() {
        System.out.println("1. Registrar cliente");
        System.out.println("2. Listar clientes");
    }

    @Override
    protected void ejecutarOpcion(int opcion) throws SistemaPedidosException {
        switch (opcion) {
            case 1:
                registrarCliente();
                break;
            case 2:
                listarClientes();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private void registrarCliente() throws SistemaPedidosException {
        String id = lector.leerTexto("Cédula o RIF: ");
        String nombre = lector.leerTexto("Nombre: ");
        String telefono = lector.leerTexto("Teléfono (opcional): ");
        Cliente cliente = clienteService.registrarCliente(id, nombre, telefono);
        System.out.println("Cliente registrado: " + cliente);
    }

    private void listarClientes() {
        List<Cliente> clientes = clienteService.listarClientes();
        if (clientes.isEmpty()) {
            System.out.println("No hay clientes registrados.");
            return;
        }
        System.out.println("Clientes registrados (" + clientes.size() + "):");
        for (Cliente cliente : clientes) {
            System.out.println("  " + cliente);
        }
    }
}
