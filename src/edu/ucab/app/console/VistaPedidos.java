package edu.ucab.app.console;

import edu.ucab.app.model.ItemPedido;
import edu.ucab.app.model.Pedido;
import edu.ucab.app.model.Producto;

import java.util.Locale;

/**
 * Da formato a los pedidos para mostrarlos en la consola.
 * No contiene reglas del negocio: solo presenta la información.
 */
public final class VistaPedidos {

    private VistaPedidos() {
        // Clase de utilidad: no se crean objetos de ella
    }

    public static void mostrarDetalle(Pedido pedido) {
        System.out.println("------------------------------------------------------------");
        System.out.println("Pedido " + pedido.getId() + "  |  Estado: " + pedido.getEstado());
        System.out.println("Cliente: " + pedido.getCliente());
        if (pedido.estaVacio()) {
            System.out.println("  (sin productos)");
        }
        for (ItemPedido item : pedido.getItems()) {
            Producto producto = item.getProducto();
            System.out.printf(Locale.US, "  %-8s %-24s %4d x %8.2f = %9.2f%n",
                    producto.getId(), producto.getDescripcion(), item.getCantidad(),
                    producto.getPrecio(), item.calcularSubtotal());
        }
        System.out.printf(Locale.US, "Subtotal: %.2f%n", pedido.calcularSubtotal());
        System.out.println("------------------------------------------------------------");
    }
}
