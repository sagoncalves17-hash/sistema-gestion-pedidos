package edu.ucab.app.service;

import edu.ucab.app.exception.ClienteNoEncontradoException;
import edu.ucab.app.exception.DatoInvalidoException;
import edu.ucab.app.exception.IdentificadorDuplicadoException;
import edu.ucab.app.model.Cliente;
import edu.ucab.app.repository.IRepositorio;

import java.util.List;

/**
 * Operaciones sobre los clientes: registrar, buscar y listar.
 */
public class ClienteService {

    // Depende de la interfaz, no de una implementación concreta (inversión de dependencias)
    private final IRepositorio<Cliente> repositorio;

    public ClienteService(IRepositorio<Cliente> repositorio) {
        this.repositorio = repositorio;
    }

    public Cliente registrarCliente(String id, String nombre, String telefono)
            throws DatoInvalidoException, IdentificadorDuplicadoException {
        Cliente cliente = new Cliente(id, nombre, telefono);
        if (repositorio.existe(cliente.getId())) {
            throw new IdentificadorDuplicadoException(
                    "Ya existe un cliente con el identificador " + cliente.getId());
        }
        repositorio.guardar(cliente);
        return cliente;
    }

    public Cliente buscarCliente(String id) throws ClienteNoEncontradoException {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new ClienteNoEncontradoException(
                        "No existe un cliente con el identificador " + id));
    }

    public List<Cliente> listarClientes() {
        return repositorio.listarTodos();
    }
}
