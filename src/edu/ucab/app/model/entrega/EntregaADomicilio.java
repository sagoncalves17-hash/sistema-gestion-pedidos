package edu.ucab.app.model.entrega;

/**
 * Base de las entregas a domicilio: todas cobran un costo fijo
 * más un recargo que cada una define a su manera.
 */
public abstract class EntregaADomicilio implements IModalidadEntrega {

    private final double costoFijo;

    protected EntregaADomicilio(double costoFijo) {
        this.costoFijo = costoFijo;
    }

    public double getCostoFijo() {
        return costoFijo;
    }

    @Override
    public double calcularCosto(double subtotal) {
        return costoFijo + calcularRecargo(subtotal);
    }

    protected abstract double calcularRecargo(double subtotal);
}
