package com.desarrollo.reposys.service;

import com.desarrollo.reposys.model.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Fila lista para mostrar en tablas (evita LazyInitializationException en la vista). */
public record ResumenPedido(Long id, String cliente, LocalDateTime fechaEntrega, EstadoPedido estado,
                            BigDecimal total, BigDecimal pagado, BigDecimal saldo) {
}
