package edu.ucab.app.console;

import edu.ucab.app.exception.SistemaPedidosException;
import edu.ucab.app.service.ClienteService;
import edu.ucab.app.service.ProductoService;

/**
 * Menú principal: da acceso a los demás menús.
 */
public class MenuPrincipal extends Menu {

    private final MenuClientes menuClientes;
    private final MenuProductos menuProductos;

    public MenuPrincipal(LectorConsola lector, ClienteService clienteService,
                         ProductoService productoService) {
        super("SISTEMA DE GESTIÓN DE PEDIDOS", lector);
        this.menuClientes = new MenuClientes(lector, clienteService);
        this.menuProductos = new MenuProductos(lector, productoService);
    }

    @Override
    protected void imprimirOpciones() {
        System.out.println("1. Clientes");
        System.out.println("2. Productos");
    }

    @Override
    protected String textoOpcionSalida() {
        return "Salir";
    }

    @Override
    protected void ejecutarOpcion(int opcion) throws SistemaPedidosException {
        switch (opcion) {
            case 1:
                menuClientes.mostrar();
                break;
            case 2:
                menuProductos.mostrar();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }
}
