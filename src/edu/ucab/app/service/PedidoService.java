package edu.ucab.app.service;

import edu.ucab.app.exception.ClienteNoEncontradoException;
import edu.ucab.app.exception.DatoInvalidoException;
import edu.ucab.app.exception.PedidoNoEncontradoException;
import edu.ucab.app.exception.SistemaPedidosException;
import edu.ucab.app.model.Cliente;
import edu.ucab.app.model.EstadoPedido;
import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.Producto;
import edu.ucab.app.model.entrega.CatalogoModalidades;
import edu.ucab.app.model.entrega.IModalidadEntrega;
import edu.ucab.app.repository.IRepositorio;

import java.util.List;

/**
 * Coordina las operaciones sobre los pedidos: busca los clientes y productos
 * necesarios y le pide al pedido que aplique sus propias reglas.
 */
public class PedidoService {

    // Recibe sus dependencias desde fuera: no crea el repositorio ni el catálogo
    private final IRepositorio<Pedido> repositorio;
    private final ClienteService clienteService;
    private final ProductoService productoService;
    private final CatalogoModalidades catalogo;
    private int ultimoNumero;

    public PedidoService(IRepositorio<Pedido> repositorio, ClienteService clienteService,
                         ProductoService productoService, CatalogoModalidades catalogo) {
        this.repositorio = repositorio;
        this.clienteService = clienteService;
        this.productoService = productoService;
        this.catalogo = catalogo;
        this.ultimoNumero = 0;
    }

    public Pedido crearPedido(String clienteId)
            throws ClienteNoEncontradoException, DatoInvalidoException {
        Cliente cliente = clienteService.buscarCliente(clienteId);
        Pedido pedido = new Pedido(generarId(), cliente);
        repositorio.guardar(pedido);
        return pedido;
    }

    public void agregarProducto(String pedidoId, String productoId, int cantidad)
            throws SistemaPedidosException {
        Pedido pedido = buscarPedido(pedidoId);
        Producto producto = productoService.buscarProducto(productoId);
        pedido.agregarProducto(producto, cantidad);
    }

    public void eliminarProducto(String pedidoId, String productoId) throws SistemaPedidosException {
        Pedido pedido = buscarPedido(pedidoId);
        pedido.eliminarProducto(productoId);
    }

    // Solo se aceptan las modalidades registradas en el catálogo
    public void seleccionarModalidad(String pedidoId, String codigoModalidad)
            throws SistemaPedidosException {
        Pedido pedido = buscarPedido(pedidoId);
        IModalidadEntrega modalidad = catalogo.buscar(codigoModalidad)
                .orElseThrow(() -> new DatoInvalidoException(
                        "Modalidad de entrega no reconocida: " + codigoModalidad));
        pedido.seleccionarModalidad(modalidad);
    }

    public List<IModalidadEntrega> listarModalidades() {
        return catalogo.listar();
    }

    public void confirmarPedido(String pedidoId) throws SistemaPedidosException {
        buscarPedido(pedidoId).confirmar();
    }

    public void procesarPedido(String pedidoId) throws SistemaPedidosException {
        buscarPedido(pedidoId).procesar();
    }

    public void cancelarPedido(String pedidoId) throws SistemaPedidosException {
        buscarPedido(pedidoId).cancelar();
    }

    public Pedido buscarPedido(String id) throws PedidoNoEncontradoException {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new PedidoNoEncontradoException(
                        "No existe un pedido con el identificador " + id));
    }

    // ----- Consultas: solo leen, no modifican ningún pedido -----

    public List<Pedido> listarPedidos() {
        return repositorio.listarTodos();
    }

    public List<Pedido> pedidosDeCliente(String clienteId) throws ClienteNoEncontradoException {
        Cliente cliente = clienteService.buscarCliente(clienteId);
        return repositorio.buscarPor(pedido -> pedido.getCliente().equals(cliente));
    }

    public List<Pedido> pedidosPorEstado(EstadoPedido estado) {
        return repositorio.buscarPor(pedido -> pedido.getEstado() == estado);
    }

    // Genera identificadores únicos: PED-001, PED-002, ...
    private String generarId() {
        String id;
        do {
            ultimoNumero++;
            id = String.format("PED-%03d", ultimoNumero);
        } while (repositorio.existe(id));
        return id;
    }
}
