package edu.ucab.app.model.entrega;

/**
 * Forma de entregar un pedido. Cada modalidad sabe calcular su propio costo
 * (patrón Strategy): el pedido solo le pide el costo, sin saber cuál es.
 */
public interface IModalidadEntrega {

    String getCodigo();

    String getNombre();

    String getDescripcionCosto();

    double calcularCosto(double subtotal);
}
