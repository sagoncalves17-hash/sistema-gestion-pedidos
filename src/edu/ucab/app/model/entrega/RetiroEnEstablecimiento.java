package edu.ucab.app.model.entrega;

/**
 * El cliente retira personalmente el pedido. No tiene costo adicional.
 */
public class RetiroEnEstablecimiento implements IModalidadEntrega {

    public static final String CODIGO = "RETIRO";

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String getNombre() {
        return "Retiro en establecimiento";
    }

    @Override
    public String getDescripcionCosto() {
        return "sin costo adicional";
    }

    @Override
    public double calcularCosto(double subtotal) {
        return 0;
    }
}
