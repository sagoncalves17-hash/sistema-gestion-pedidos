package edu.ucab.app.repository;

import edu.ucab.app.model.Entidad;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Operaciones de almacenamiento que necesita el sistema para cualquier tipo de entidad.
 * Es genérica: el mismo contrato sirve para clientes, productos y pedidos.
 *
 * @param <T> tipo de entidad que se guarda (debe heredar de Entidad)
 */
public interface IRepositorio<T extends Entidad> {

    void guardar(T entidad);

    // Optional evita devolver null cuando el identificador no existe
    Optional<T> buscarPorId(String id);

    boolean existe(String id);

    List<T> listarTodos();

    List<T> buscarPor(Predicate<T> criterio);
}
