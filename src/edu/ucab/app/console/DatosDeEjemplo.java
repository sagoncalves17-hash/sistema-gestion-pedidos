package edu.ucab.app.console;

import edu.ucab.app.exception.SistemaPedidosException;
import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.entrega.EntregaEstandar;
import edu.ucab.app.model.entrega.EntregaExpress;
import edu.ucab.app.model.entrega.RetiroEnEstablecimiento;
import edu.ucab.app.service.ClienteService;
import edu.ucab.app.service.PedidoService;
import edu.ucab.app.service.ProductoService;

/**
 * Carga clientes, productos y pedidos de ejemplo para probar el sistema
 * sin escribir todos los datos a mano.
 * Usa los mismos servicios que los menús, así que los datos cumplen todas las reglas del negocio.
 */
public class DatosDeEjemplo {

    private final ClienteService clienteService;
    private final ProductoService productoService;
    private final PedidoService pedidoService;

    public DatosDeEjemplo(ClienteService clienteService, ProductoService productoService,
                          PedidoService pedidoService) {
        this.clienteService = clienteService;
        this.productoService = productoService;
        this.pedidoService = pedidoService;
    }

    // Devuelve false si ya hay datos registrados: los ejemplos solo se cargan con el
    // sistema vacío, para no mezclarlos con otros datos ni repetir identificadores
    public boolean cargar() throws SistemaPedidosException {
        if (!sistemaVacio()) {
            return false;
        }
        cargarClientes();
        cargarProductos();
        cargarPedidos();
        return true;
    }

    private boolean sistemaVacio() {
        return clienteService.listarClientes().isEmpty()
                && productoService.listarProductos().isEmpty()
                && pedidoService.listarPedidos().isEmpty();
    }

    private void cargarClientes() throws SistemaPedidosException {
        clienteService.registrarCliente("V-12345678", "Ana Pérez", "0414-1234567");
        clienteService.registrarCliente("V-23456789", "Luis Gómez", "");
        clienteService.registrarCliente("J-30123456-7", "Comercial El Sol C.A.", "0212-7654321");
    }

    private void cargarProductos() throws SistemaPedidosException {
        productoService.registrarProducto("P001", "Harina de maíz 1 kg", 1.20);
        productoService.registrarProducto("P002", "Café molido 500 g", 4.50);
        productoService.registrarProducto("P003", "Aceite vegetal 1 L", 3.80);
        productoService.registrarProducto("P004", "Arroz 1 kg", 1.10);
        productoService.registrarProducto("P005", "Queso blanco 1 kg", 6.00);
    }

    // Un pedido en cada estado, para poder probar las consultas y las transiciones
    private void cargarPedidos() throws SistemaPedidosException {
        Pedido creado = pedidoService.crearPedido("V-12345678");
        pedidoService.agregarProducto(creado.getId(), "P001", 5);
        pedidoService.agregarProducto(creado.getId(), "P003", 2);
        pedidoService.seleccionarModalidad(creado.getId(), EntregaEstandar.CODIGO);

        Pedido confirmado = pedidoService.crearPedido("J-30123456-7");
        pedidoService.agregarProducto(confirmado.getId(), "P002", 10);
        pedidoService.agregarProducto(confirmado.getId(), "P004", 20);
        pedidoService.seleccionarModalidad(confirmado.getId(), EntregaExpress.CODIGO);
        pedidoService.confirmarPedido(confirmado.getId());

        Pedido procesado = pedidoService.crearPedido("V-23456789");
        pedidoService.agregarProducto(procesado.getId(), "P005", 1);
        pedidoService.agregarProducto(procesado.getId(), "P001", 2);
        pedidoService.seleccionarModalidad(procesado.getId(), RetiroEnEstablecimiento.CODIGO);
        pedidoService.confirmarPedido(procesado.getId());
        pedidoService.procesarPedido(procesado.getId());

        Pedido cancelado = pedidoService.crearPedido("V-12345678");
        pedidoService.agregarProducto(cancelado.getId(), "P002", 1);
        pedidoService.cancelarPedido(cancelado.getId());
    }
}
