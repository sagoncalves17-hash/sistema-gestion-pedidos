package edu.ucab.app.model.entrega;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Modalidades de entrega que el sistema reconoce.
 * Para agregar una modalidad nueva basta con crear su clase y registrarla aquí:
 * no hay que modificar Pedido, los servicios ni los menús.
 */
public class CatalogoModalidades {

    private final Map<String, IModalidadEntrega> modalidades = new LinkedHashMap<>();

    public static CatalogoModalidades conModalidadesPorDefecto() {
        CatalogoModalidades catalogo = new CatalogoModalidades();
        catalogo.registrar(new RetiroEnEstablecimiento());
        catalogo.registrar(new EntregaEstandar());
        catalogo.registrar(new EntregaExpress());
        return catalogo;
    }

    public void registrar(IModalidadEntrega modalidad) {
        modalidades.put(modalidad.getCodigo(), modalidad);
    }

    public Optional<IModalidadEntrega> buscar(String codigo) {
        return Optional.ofNullable(modalidades.get(codigo));
    }

    public List<IModalidadEntrega> listar() {
        return new ArrayList<>(modalidades.values());
    }
}
