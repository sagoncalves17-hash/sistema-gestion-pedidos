package edu.ucab.app.model.entrega;

/**
 * Entrega express: costo fijo de 10 unidades monetarias
 * más un recargo del 5 % del subtotal del pedido.
 */
public class EntregaExpress extends EntregaADomicilio {

    public static final String CODIGO = "EXPRESS";
    private static final double PORCENTAJE_RECARGO = 0.05;

    public EntregaExpress() {
        super(10.0);
    }

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String getNombre() {
        return "Entrega express";
    }

    @Override
    public String getDescripcionCosto() {
        return "10.00 + 5% del subtotal";
    }

    @Override
    protected double calcularRecargo(double subtotal) {
        return subtotal * PORCENTAJE_RECARGO;
    }
}
