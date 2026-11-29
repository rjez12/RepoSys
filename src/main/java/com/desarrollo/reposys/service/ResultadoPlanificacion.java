package com.desarrollo.reposys.service;

import com.desarrollo.reposys.model.TareaProduccion;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Si {@code tareas} está vacía hubo conflicto: el pedido no cabe antes de la entrega
 * y {@code alternativas} sugiere otras horas de entrega posibles.
 */
public record ResultadoPlanificacion(List<TareaProduccion> tareas, List<LocalDateTime> alternativas, String mensaje) {

    public boolean tieneHorario() {
        return !tareas.isEmpty();
    }
}
