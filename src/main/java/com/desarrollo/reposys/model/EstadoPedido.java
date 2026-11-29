package com.desarrollo.reposys.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Ciclo de vida de un pedido. Las transiciones permitidas evitan, por ejemplo,
 * entregar un pedido que nunca se confirmó.
 */
public enum EstadoPedido {
    PENDIENTE,      // registrado, aún sin verificar insumos ni horario
    CONFIRMADO,     // insumos descontados y tareas programadas
    EN_PRODUCCION,
    LISTO,
    ENTREGADO,
    CANCELADO;

    public Set<EstadoPedido> siguientesPermitidos() {
        return switch (this) {
            case PENDIENTE -> EnumSet.of(CONFIRMADO, CANCELADO);
            case CONFIRMADO -> EnumSet.of(EN_PRODUCCION, CANCELADO);
            case EN_PRODUCCION -> EnumSet.of(LISTO);
            case LISTO -> EnumSet.of(ENTREGADO);
            case ENTREGADO, CANCELADO -> EnumSet.noneOf(EstadoPedido.class);
        };
    }

    public boolean puedePasarA(EstadoPedido destino) {
        return siguientesPermitidos().contains(destino);
    }

    /** Un pedido "activo" ocupa recursos de producción. */
    public boolean esActivo() {
        return this == CONFIRMADO || this == EN_PRODUCCION;
    }
}
