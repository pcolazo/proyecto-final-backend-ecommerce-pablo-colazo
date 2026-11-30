package com.techlab.ecommerce.model;

/**
 * Estados de un pedido y transiciones permitidas:
 * PENDIENTE -> CONFIRMADO -> ENVIADO -> ENTREGADO, y CANCELADO desde PENDIENTE o CONFIRMADO.
 */
public enum EstadoPedido {
    PENDIENTE,
    CONFIRMADO,
    ENVIADO,
    ENTREGADO,
    CANCELADO;

    public boolean puedePasarA(EstadoPedido nuevo) {
        switch (this) {
            case PENDIENTE:
                return nuevo == CONFIRMADO || nuevo == CANCELADO;
            case CONFIRMADO:
                return nuevo == ENVIADO || nuevo == CANCELADO;
            case ENVIADO:
                return nuevo == ENTREGADO;
            default:
                return false; // ENTREGADO y CANCELADO son estados finales
        }
    }
}
