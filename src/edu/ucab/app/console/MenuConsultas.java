package edu.ucab.app.console;

import edu.ucab.app.exception.SistemaPedidosException;
import edu.ucab.app.model.EstadoPedido;
import edu.ucab.app.service.PedidoService;

/**
 * Menú de consultas de pedidos. Solo muestra información: no modifica nada.
 */
public class MenuConsultas extends Menu {

    private final PedidoService pedidoService;

    public MenuConsultas(LectorConsola lector, PedidoService pedidoService) {
        super("CONSULTAS", lector);
        this.pedidoService = pedidoService;
    }

    @Override
    protected void imprimirOpciones() {
        System.out.println("1. Buscar pedido por identificador");
        System.out.println("2. Ver todos los pedidos");
        System.out.println("3. Ver pedidos de un cliente");
        System.out.println("4. Ver pedidos por estado");
    }

    @Override
    protected void ejecutarOpcion(int opcion) throws SistemaPedidosException {
        switch (opcion) {
            case 1:
                buscarPorId();
                break;
            case 2:
                VistaPedidos.mostrarLista(pedidoService.listarPedidos(), "No hay pedidos registrados.");
                break;
            case 3:
                verPorCliente();
                break;
            case 4:
                verPorEstado();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private void buscarPorId() throws SistemaPedidosException {
        String pedidoId = lector.leerTexto("Id del pedido (ej. PED-001): ");
        VistaPedidos.mostrarDetalle(pedidoService.buscarPedido(pedidoId));
    }

    private void verPorCliente() throws SistemaPedidosException {
        String clienteId = lector.leerTexto("Cédula o RIF del cliente: ");
        VistaPedidos.mostrarLista(pedidoService.pedidosDeCliente(clienteId),
                "El cliente " + clienteId + " no tiene pedidos.");
    }

    private void verPorEstado() {
        EstadoPedido[] estados = EstadoPedido.values();
        for (int i = 0; i < estados.length; i++) {
            System.out.println("  " + (i + 1) + ". " + estados[i]);
        }
        int opcion = lector.leerEntero("Seleccione el estado: ");
        if (opcion < 1 || opcion > estados.length) {
            System.out.println("Opción no válida.");
            return;
        }
        EstadoPedido estado = estados[opcion - 1];
        VistaPedidos.mostrarLista(pedidoService.pedidosPorEstado(estado),
                "No hay pedidos en estado " + estado + ".");
    }
}
