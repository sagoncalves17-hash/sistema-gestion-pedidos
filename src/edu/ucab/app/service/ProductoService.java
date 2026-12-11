package edu.ucab.app.service;

import edu.ucab.app.exception.DatoInvalidoException;
import edu.ucab.app.exception.IdentificadorDuplicadoException;
import edu.ucab.app.exception.ProductoNoEncontradoException;
import edu.ucab.app.model.Producto;
import edu.ucab.app.repository.IRepositorio;

import java.util.List;

/**
 * Operaciones sobre los productos: registrar, buscar y listar.
 */
public class ProductoService {

    // Depende de la interfaz, no de una implementación concreta (inversión de dependencias)
    private final IRepositorio<Producto> repositorio;

    public ProductoService(IRepositorio<Producto> repositorio) {
        this.repositorio = repositorio;
    }

    public Producto registrarProducto(String id, String descripcion, double precio)
            throws DatoInvalidoException, IdentificadorDuplicadoException {
        // El constructor de Producto valida la descripción y el precio
        Producto producto = new Producto(id, descripcion, precio);
        if (repositorio.existe(producto.getId())) {
            throw new IdentificadorDuplicadoException(
                    "Ya existe un producto con el código " + producto.getId());
        }
        repositorio.guardar(producto);
        return producto;
    }

    public Producto buscarProducto(String id) throws ProductoNoEncontradoException {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(
                        "No existe un producto con el código " + id));
    }

    public List<Producto> listarProductos() {
        return repositorio.listarTodos();
    }
}
