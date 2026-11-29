package com.desarrollo.reposys.service;

import java.math.BigDecimal;
import java.util.List;

/** Lo que se le muestra al usuario antes de confirmar un pedido. */
public record VerificacionPedido(Long pedidoId,
                                 BigDecimal total,
                                 BigDecimal costoEstimado,
                                 List<RequerimientoIngrediente> requerimientos,
                                 ResultadoPlanificacion planificacion) {

    public List<RequerimientoIngrediente> faltantes() {
        return requerimientos.stream().filter(r -> !r.alcanza()).toList();
    }

    public boolean puedeConfirmar() {
        return faltantes().isEmpty() && planificacion.tieneHorario();
    }

    public BigDecimal gananciaEstimada() {
        return total.subtract(costoEstimado);
    }
}
