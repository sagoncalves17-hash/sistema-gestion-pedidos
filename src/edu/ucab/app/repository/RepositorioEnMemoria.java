package edu.ucab.app.repository;

import edu.ucab.app.model.Entidad;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Guarda las entidades en memoria mientras el programa está en ejecución.
 * Usa un Map cuya clave es el identificador; LinkedHashMap conserva el orden de registro.
 *
 * @param <T> tipo de entidad que se guarda
 */
public class RepositorioEnMemoria<T extends Entidad> implements IRepositorio<T> {

    private final Map<String, T> datos = new LinkedHashMap<>();

    @Override
    public void guardar(T entidad) {
        Objects.requireNonNull(entidad, "No se puede guardar una entidad nula");
        datos.put(entidad.getId(), entidad);
    }

    @Override
    public Optional<T> buscarPorId(String id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public boolean existe(String id) {
        return datos.containsKey(id);
    }

    // Se devuelve una copia: quien consulta no puede alterar el contenido del repositorio
    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public List<T> buscarPor(Predicate<T> criterio) {
        List<T> resultado = new ArrayList<>();
        for (T entidad : datos.values()) {
            if (criterio.test(entidad)) {
                resultado.add(entidad);
            }
        }
        return resultado;
    }
}
