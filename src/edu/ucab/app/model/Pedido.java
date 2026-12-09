package edu.ucab.app.model;

import edu.ucab.app.exception.DatoInvalidoException;
import edu.ucab.app.exception.ModalidadNoSeleccionadaException;
import edu.ucab.app.exception.OperacionNoPermitidaException;
import edu.ucab.app.exception.PedidoException;
import edu.ucab.app.exception.PedidoVacioException;
import edu.ucab.app.exception.ProductoNoEnPedidoException;
import edu.ucab.app.exception.ProductoRepetidoException;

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
    private TipoEntrega tipoEntrega; // null mientras no se elija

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

    public void seleccionarTipoEntrega(TipoEntrega tipo)
            throws OperacionNoPermitidaException, DatoInvalidoException {
        verificarModificable();
        if (tipo == null) {
            throw new DatoInvalidoException("Debe indicar una modalidad de entrega");
        }
        this.tipoEntrega = tipo;
    }

    // Solo un pedido CREADO, con productos y con modalidad de entrega puede confirmarse
    public void confirmar() throws PedidoException {
        if (estado != EstadoPedido.CREADO) {
            throw new OperacionNoPermitidaException(
                    "No se puede confirmar un pedido en estado " + estado);
        }
        if (items.isEmpty()) {
            throw new PedidoVacioException(
                    "No se puede confirmar el pedido " + getId() + " porque está vacío");
        }
        if (tipoEntrega == null) {
            throw new ModalidadNoSeleccionadaException(
                    "Debe seleccionar una modalidad de entrega antes de confirmar el pedido " + getId());
        }
        estado = EstadoPedido.CONFIRMADO;
    }

    // Solo un pedido CONFIRMADO puede procesarse
    public void procesar() throws OperacionNoPermitidaException {
        if (estado != EstadoPedido.CONFIRMADO) {
            throw new OperacionNoPermitidaException(
                    "No se puede procesar un pedido en estado " + estado);
        }
        estado = EstadoPedido.PROCESADO;
    }

    // Solo un pedido CREADO puede cancelarse; una vez confirmado ya no
    public void cancelar() throws OperacionNoPermitidaException {
        if (estado != EstadoPedido.CREADO) {
            throw new OperacionNoPermitidaException(
                    "No se puede cancelar un pedido en estado " + estado);
        }
        estado = EstadoPedido.CANCELADO;
    }

    public double calcularSubtotal() {
        double subtotal = 0;
        for (ItemPedido item : items.values()) {
            subtotal += item.calcularSubtotal();
        }
        return subtotal;
    }

    // Cada modalidad tiene su propia fórmula de costo
    public double calcularCostoEntrega() {
        if (tipoEntrega == null) {
            return 0;
        }
        switch (tipoEntrega) {
            case RETIRO_EN_ESTABLECIMIENTO:
                return 0;
            case ESTANDAR:
                return 5;
            case EXPRESS:
                return 10 + calcularSubtotal() * 0.05;
            default:
                return 0;
        }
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

    public TipoEntrega getTipoEntrega() {
        return tipoEntrega;
    }

    private void verificarModificable() throws OperacionNoPermitidaException {
        if (estado != EstadoPedido.CREADO) {
            throw new OperacionNoPermitidaException(
                    "No se puede modificar un pedido en estado " + estado);
        }
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s | Cliente: %s | Estado: %s | Total: %.2f",
                getId(), cliente.getNombre(), estado, calcularTotal());
    }
}
