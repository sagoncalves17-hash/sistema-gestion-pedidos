package edu.ucab.app.console;

import edu.ucab.app.exception.SistemaPedidosException;
import edu.ucab.app.service.ClienteService;
import edu.ucab.app.service.PedidoService;
import edu.ucab.app.service.ProductoService;

/**
 * Menú principal: da acceso a los demás menús.
 */
public class MenuPrincipal extends Menu {

    private final MenuClientes menuClientes;
    private final MenuProductos menuProductos;
    private final MenuPedidos menuPedidos;
    private final MenuConsultas menuConsultas;
    private final DatosDeEjemplo datosDeEjemplo;

    public MenuPrincipal(LectorConsola lector, ClienteService clienteService,
                         ProductoService productoService, PedidoService pedidoService) {
        super("SISTEMA DE GESTIÓN DE PEDIDOS", lector);
        this.menuClientes = new MenuClientes(lector, clienteService);
        this.menuProductos = new MenuProductos(lector, productoService);
        this.menuPedidos = new MenuPedidos(lector, pedidoService);
        this.menuConsultas = new MenuConsultas(lector, pedidoService);
        this.datosDeEjemplo = new DatosDeEjemplo(clienteService, productoService, pedidoService);
    }

    @Override
    protected void imprimirOpciones() {
        System.out.println("1. Clientes");
        System.out.println("2. Productos");
        System.out.println("3. Pedidos");
        System.out.println("4. Consultas");
        System.out.println("5. Cargar datos de ejemplo");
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
            case 3:
                menuPedidos.mostrar();
                break;
            case 4:
                menuConsultas.mostrar();
                break;
            case 5:
                cargarDatosDeEjemplo();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private void cargarDatosDeEjemplo() throws SistemaPedidosException {
        if (datosDeEjemplo.cargar()) {
            System.out.println("Datos de ejemplo cargados: 3 clientes, 5 productos y 4 pedidos "
                    + "(uno en cada estado).");
        } else {
            System.out.println("Los datos de ejemplo solo se pueden cargar cuando no hay datos registrados.");
        }
    }
}
