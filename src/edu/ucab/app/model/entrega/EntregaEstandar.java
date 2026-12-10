package edu.ucab.app.model.entrega;

/**
 * Entrega estándar: costo fijo de 5 unidades monetarias, sin recargo.
 */
public class EntregaEstandar extends EntregaADomicilio {

    public static final String CODIGO = "ESTANDAR";

    public EntregaEstandar() {
        super(5.0);
    }

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String getNombre() {
        return "Entrega estándar";
    }

    @Override
    public String getDescripcionCosto() {
        return "5.00 fijo";
    }

    @Override
    protected double calcularRecargo(double subtotal) {
        return 0;
    }
}
