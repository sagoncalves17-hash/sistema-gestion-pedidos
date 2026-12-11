package edu.ucab.app.console;

import edu.ucab.app.model.Cliente;
import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.Producto;
import edu.ucab.app.model.entrega.CatalogoModalidades;
import edu.ucab.app.repository.IRepositorio;
import edu.ucab.app.repository.RepositorioEnMemoria;
import edu.ucab.app.service.ClienteService;
import edu.ucab.app.service.PedidoService;
import edu.ucab.app.service.ProductoService;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Punto de entrada. Crea los objetos del sistema, los conecta entre sí
 * y arranca el menú principal.
 */
public class Main {

    public static void main(String[] args) {
        // Almacenamiento en memoria: los servicios lo reciben a través de la interfaz IRepositorio
        IRepositorio<Cliente> repositorioClientes = new RepositorioEnMemoria<>();
        IRepositorio<Producto> repositorioProductos = new RepositorioEnMemoria<>();
        IRepositorio<Pedido> repositorioPedidos = new RepositorioEnMemoria<>();

        ClienteService clienteService = new ClienteService(repositorioClientes);
        ProductoService productoService = new ProductoService(repositorioProductos);
        PedidoService pedidoService = new PedidoService(repositorioPedidos, clienteService,
                productoService, CatalogoModalidades.conModalidadesPorDefecto());

        System.out.println("Sistema de Gestión de Pedidos y Entregas");

        // try-with-resources: el Scanner se cierra solo al terminar
        try (Scanner scanner = new Scanner(System.in)) {
            LectorConsola lector = new LectorConsola(scanner);
            MenuPrincipal menu = new MenuPrincipal(lector, clienteService, productoService,
                    pedidoService);
            menu.mostrar();
        } catch (NoSuchElementException e) {
            // Scanner lanza esta excepción si la entrada se acaba antes de elegir "Salir"
            // (por ejemplo, al usar un archivo de entrada). Se cierra ordenadamente.
            System.out.println();
            System.out.println("No hay más datos de entrada.");
        }
        System.out.println("Hasta luego.");
    }
}
