package edu.ucab.app.console;

import edu.ucab.app.exception.SistemaPedidosException;
import edu.ucab.app.model.Pedido;
import edu.ucab.app.service.PedidoService;

/**
 * Menú para crear pedidos y manejar sus productos.
 */
public class MenuPedidos extends Menu {

    private final PedidoService pedidoService;

    public MenuPedidos(LectorConsola lector, PedidoService pedidoService) {
        super("PEDIDOS", lector);
        this.pedidoService = pedidoService;
    }

    @Override
    protected void imprimirOpciones() {
        System.out.println("1. Crear pedido");
        System.out.println("2. Agregar producto a un pedido");
        System.out.println("3. Eliminar producto de un pedido");
        System.out.println("4. Ver detalle de un pedido");
    }

    @Override
    protected void ejecutarOpcion(int opcion) throws SistemaPedidosException {
        switch (opcion) {
            case 1:
                crearPedido();
                break;
            case 2:
                agregarProducto();
                break;
            case 3:
                eliminarProducto();
                break;
            case 4:
                verDetalle();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private void crearPedido() throws SistemaPedidosException {
        String clienteId = lector.leerTexto("Cédula o RIF del cliente: ");
        Pedido pedido = pedidoService.crearPedido(clienteId);
        System.out.println("Pedido creado: " + pedido.getId() + " (estado " + pedido.getEstado() + ")");
    }

    private void agregarProducto() throws SistemaPedidosException {
        String pedidoId = lector.leerTexto("Id del pedido (ej. PED-001): ");
        String productoId = lector.leerTexto("Código del producto: ");
        int cantidad = lector.leerEntero("Cantidad: ");
        pedidoService.agregarProducto(pedidoId, productoId, cantidad);
        System.out.println("Producto agregado.");
        VistaPedidos.mostrarDetalle(pedidoService.buscarPedido(pedidoId));
    }

    private void eliminarProducto() throws SistemaPedidosException {
        String pedidoId = lector.leerTexto("Id del pedido (ej. PED-001): ");
        String productoId = lector.leerTexto("Código del producto a eliminar: ");
        pedidoService.eliminarProducto(pedidoId, productoId);
        System.out.println("Producto eliminado.");
        VistaPedidos.mostrarDetalle(pedidoService.buscarPedido(pedidoId));
    }

    private void verDetalle() throws SistemaPedidosException {
        String pedidoId = lector.leerTexto("Id del pedido (ej. PED-001): ");
        VistaPedidos.mostrarDetalle(pedidoService.buscarPedido(pedidoId));
    }
}
