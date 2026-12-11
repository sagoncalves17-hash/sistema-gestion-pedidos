package edu.ucab.app.console;

import edu.ucab.app.exception.SistemaPedidosException;
import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.entrega.IModalidadEntrega;
import edu.ucab.app.service.PedidoService;

import java.util.List;
import java.util.Locale;

/**
 * Menú para crear pedidos, manejar sus productos, elegir la entrega
 * y cambiar su estado.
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
        System.out.println("4. Seleccionar modalidad de entrega");
        System.out.println("5. Ver detalle de un pedido");
        System.out.println("6. Confirmar pedido");
        System.out.println("7. Procesar pedido");
        System.out.println("8. Cancelar pedido");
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
                seleccionarModalidad();
                break;
            case 5:
                verDetalle();
                break;
            case 6:
                confirmarPedido();
                break;
            case 7:
                procesarPedido();
                break;
            case 8:
                cancelarPedido();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private String leerIdPedido() {
        return lector.leerTexto("Id del pedido (ej. PED-001): ");
    }

    private void crearPedido() throws SistemaPedidosException {
        String clienteId = lector.leerTexto("Cédula o RIF del cliente: ");
        Pedido pedido = pedidoService.crearPedido(clienteId);
        System.out.println("Pedido creado: " + pedido.getId() + " (estado " + pedido.getEstado() + ")");
    }

    // En las operaciones sobre un pedido existente se busca el pedido primero:
    // si no existe, se avisa antes de pedir los demás datos
    private void agregarProducto() throws SistemaPedidosException {
        Pedido pedido = pedidoService.buscarPedido(leerIdPedido());
        String productoId = lector.leerTexto("Código del producto: ");
        int cantidad = lector.leerEntero("Cantidad: ");
        pedidoService.agregarProducto(pedido.getId(), productoId, cantidad);
        System.out.println("Producto agregado.");
        VistaPedidos.mostrarDetalle(pedido);
    }

    private void eliminarProducto() throws SistemaPedidosException {
        Pedido pedido = pedidoService.buscarPedido(leerIdPedido());
        String productoId = lector.leerTexto("Código del producto a eliminar: ");
        pedidoService.eliminarProducto(pedido.getId(), productoId);
        System.out.println("Producto eliminado.");
        VistaPedidos.mostrarDetalle(pedido);
    }

    private void seleccionarModalidad() throws SistemaPedidosException {
        Pedido pedido = pedidoService.buscarPedido(leerIdPedido());
        List<IModalidadEntrega> modalidades = pedidoService.listarModalidades();
        System.out.println("Modalidades de entrega:");
        for (int i = 0; i < modalidades.size(); i++) {
            IModalidadEntrega modalidad = modalidades.get(i);
            System.out.println("  " + (i + 1) + ". " + modalidad.getNombre()
                    + " (" + modalidad.getDescripcionCosto() + ")");
        }
        int opcion = lector.leerEntero("Seleccione la modalidad: ");
        if (opcion < 1 || opcion > modalidades.size()) {
            System.out.println("Opción no válida.");
            return;
        }
        IModalidadEntrega elegida = modalidades.get(opcion - 1);
        pedidoService.seleccionarModalidad(pedido.getId(), elegida.getCodigo());
        System.out.println("Modalidad seleccionada: " + elegida.getNombre());
        VistaPedidos.mostrarDetalle(pedido);
    }

    private void verDetalle() throws SistemaPedidosException {
        VistaPedidos.mostrarDetalle(pedidoService.buscarPedido(leerIdPedido()));
    }

    private void confirmarPedido() throws SistemaPedidosException {
        String pedidoId = leerIdPedido();
        pedidoService.confirmarPedido(pedidoId);
        Pedido pedido = pedidoService.buscarPedido(pedidoId);
        System.out.printf(Locale.US, "Pedido %s confirmado. Total a pagar: %.2f%n",
                pedido.getId(), pedido.calcularTotal());
    }

    private void procesarPedido() throws SistemaPedidosException {
        String pedidoId = leerIdPedido();
        pedidoService.procesarPedido(pedidoId);
        System.out.println("Pedido " + pedidoId + " procesado.");
    }

    private void cancelarPedido() throws SistemaPedidosException {
        String pedidoId = leerIdPedido();
        pedidoService.cancelarPedido(pedidoId);
        System.out.println("Pedido " + pedidoId + " cancelado.");
    }
}
