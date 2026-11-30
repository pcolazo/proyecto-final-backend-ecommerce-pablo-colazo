package com.techlab.ecommerce.exception;

/**
 * Se lanza cuando se pide mas cantidad que el stock disponible. Responde 400.
 * Es no verificada (RuntimeException) para que Spring haga rollback de la transaccion.
 */
public class StockInsuficienteException extends RuntimeException {

    private final String producto;
    private final int stockDisponible;
    private final int cantidadSolicitada;

    public StockInsuficienteException(String producto, int stockDisponible, int cantidadSolicitada) {
        super("Stock insuficiente para '" + producto + "': disponible " + stockDisponible
                + ", solicitado " + cantidadSolicitada);
        this.producto = producto;
        this.stockDisponible = stockDisponible;
        this.cantidadSolicitada = cantidadSolicitada;
    }

    public String getProducto() {
        return producto;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public int getCantidadSolicitada() {
        return cantidadSolicitada;
    }
}
