package edu.ucab.app.console;

import edu.ucab.app.exception.SistemaPedidosException;
import edu.ucab.app.model.Producto;
import edu.ucab.app.service.ProductoService;

import java.util.List;

/**
 * Menú para registrar y listar productos.
 */
public class MenuProductos extends Menu {

    private final ProductoService productoService;

    public MenuProductos(LectorConsola lector, ProductoService productoService) {
        super("PRODUCTOS", lector);
        this.productoService = productoService;
    }

    @Override
    protected void imprimirOpciones() {
        System.out.println("1. Registrar producto");
        System.out.println("2. Listar productos");
    }

    @Override
    protected void ejecutarOpcion(int opcion) throws SistemaPedidosException {
        switch (opcion) {
            case 1:
                registrarProducto();
                break;
            case 2:
                listarProductos();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private void registrarProducto() throws SistemaPedidosException {
        String id = lector.leerTexto("Código: ");
        String descripcion = lector.leerTexto("Descripción: ");
        double precio = lector.leerDecimal("Precio: ");
        Producto producto = productoService.registrarProducto(id, descripcion, precio);
        System.out.println("Producto registrado: " + producto);
    }

    private void listarProductos() {
        List<Producto> productos = productoService.listarProductos();
        if (productos.isEmpty()) {
            System.out.println("No hay productos registrados.");
            return;
        }
        System.out.println("Productos registrados (" + productos.size() + "):");
        for (Producto producto : productos) {
            System.out.println("  " + producto);
        }
    }
}
