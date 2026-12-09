package edu.ucab.app.model;

import edu.ucab.app.exception.DatoInvalidoException;
import edu.ucab.app.exception.ModalidadNoSeleccionadaException;
import edu.ucab.app.exception.OperacionNoPermitidaException;
import edu.ucab.app.exception.PedidoException;
import edu.ucab.app.exception.PedidoVacioException;
import edu.ucab.app.exception.ProductoNoEnPedidoException;
import edu.ucab.app.exception.ProductoRepetidoException;
import edu.ucab.app.model.entrega.IModalidadEntrega;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pedido de un cliente. Controla sus propios productos y su estado:
 * ninguna regla del pedido puede saltarse desde fuera de esta clase.
 */
public class Pedido extends Entidad {

    private final Cliente cliente;
    // La clave es el código del producto: así un producto no puede repetirse en el pedido
    private final Map<String, ItemPedido> items;
    private EstadoPedido estado;
    private IModalidadEntrega modalidad; // null mientras no se elija

    public Pedido(String id, Cliente cliente) throws DatoInvalidoException {
        super(id);
        if (cliente == null) {
            throw new DatoInvalidoException("El pedido debe pertenecer a un cliente");
        }
        this.cliente = cliente;
        this.items = new LinkedHashMap<>();
        this.estado = EstadoPedido.CREADO;
    }

    public void agregarProducto(Producto producto, int cantidad)
            throws PedidoException, DatoInvalidoException {
        verificarModificable();
        ItemPedido item = new ItemPedido(producto, cantidad);
        if (items.containsKey(producto.getId())) {
            throw new ProductoRepetidoException(
                    "El producto " + producto.getId() + " ya está en el pedido " + getId());
        }
        items.put(producto.getId(), item);
    }

    public void eliminarProducto(String productoId) throws PedidoException {
        verificarModificable();
        if (!items.containsKey(productoId)) {
            throw new ProductoNoEnPedidoException(
                    "El producto " + productoId + " no está en el pedido " + getId());
        }
        items.remove(productoId);
    }

    public void seleccionarModalidad(IModalidadEntrega modalidad)
            throws OperacionNoPermitidaException, DatoInvalidoException {
        verificarModificable();
        if (modalidad == null) {
            throw new DatoInvalidoException("Debe indicar una modalidad de entrega");
        }
        this.modalidad = modalidad;
    }

    // Además de la transición válida, para confirmar se necesitan productos y modalidad
    public void confirmar() throws PedidoException {
        verificarTransicion(EstadoPedido.CONFIRMADO, "confirmar");
        if (items.isEmpty()) {
            throw new PedidoVacioException(
                    "No se puede confirmar el pedido " + getId() + " porque está vacío");
        }
        if (modalidad == null) {
            throw new ModalidadNoSeleccionadaException(
                    "Debe seleccionar una modalidad de entrega antes de confirmar el pedido " + getId());
        }
        estado = EstadoPedido.CONFIRMADO;
    }

    public void procesar() throws OperacionNoPermitidaException {
        verificarTransicion(EstadoPedido.PROCESADO, "procesar");
        estado = EstadoPedido.PROCESADO;
    }

    public void cancelar() throws OperacionNoPermitidaException {
        verificarTransicion(EstadoPedido.CANCELADO, "cancelar");
        estado = EstadoPedido.CANCELADO;
    }

    public double calcularSubtotal() {
        double subtotal = 0;
        for (ItemPedido item : items.values()) {
            subtotal += item.calcularSubtotal();
        }
        return subtotal;
    }

    // Polimorfismo: cada modalidad calcula su propio costo (patrón Strategy)
    public double calcularCostoEntrega() {
        if (modalidad == null) {
            return 0;
        }
        return modalidad.calcularCosto(calcularSubtotal());
    }

    // El total no se guarda: se calcula cada vez para que siempre esté actualizado
    public double calcularTotal() {
        return calcularSubtotal() + calcularCostoEntrega();
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    // Lista de solo lectura: los productos solo cambian a través de los métodos del pedido
    public List<ItemPedido> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    public Cliente getCliente() {
        return cliente;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public IModalidadEntrega getModalidad() {
        return modalidad;
    }

    // Las reglas de cada estado viven en EstadoPedido; el pedido solo las consulta
    private void verificarModificable() throws OperacionNoPermitidaException {
        if (!estado.permiteModificaciones()) {
            throw new OperacionNoPermitidaException(
                    "No se puede modificar un pedido en estado " + estado);
        }
    }

    private void verificarTransicion(EstadoPedido destino, String accion)
            throws OperacionNoPermitidaException {
        if (!estado.puedeCambiarA(destino)) {
            throw new OperacionNoPermitidaException(
                    "No se puede " + accion + " un pedido en estado " + estado);
        }
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s | Cliente: %s | Estado: %s | Total: %.2f",
                getId(), cliente.getNombre(), estado, calcularTotal());
    }
}
