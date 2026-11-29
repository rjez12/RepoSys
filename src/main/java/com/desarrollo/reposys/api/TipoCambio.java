package com.desarrollo.reposys.api;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @param cordobasPorDolar C$ por 1 US$
 * @param enLinea          false si la API no respondió y se usa el valor de respaldo
 */
public record TipoCambio(BigDecimal cordobasPorDolar, LocalDateTime consultado, boolean enLinea) {
}
