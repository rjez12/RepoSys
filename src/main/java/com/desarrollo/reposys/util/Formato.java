package com.desarrollo.reposys.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formato {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DecimalFormatSymbols SIMBOLOS = DecimalFormatSymbols.getInstance(Locale.US);

    private Formato() {
    }

    public static String cordobas(BigDecimal v) {
        return v == null ? "" : "C$ " + new DecimalFormat("#,##0.00", SIMBOLOS).format(v);
    }

    public static String dolares(BigDecimal v) {
        return v == null ? "" : "US$ " + new DecimalFormat("#,##0.00", SIMBOLOS).format(v);
    }

    public static String cantidad(BigDecimal v) {
        return v == null ? "" : new DecimalFormat("#,##0.###", SIMBOLOS).format(v);
    }

    public static String fechaHora(LocalDateTime t) {
        return t == null ? "" : FECHA_HORA.format(t);
    }

    /** Convierte texto del usuario a BigDecimal; acepta coma o punto decimal. */
    public static BigDecimal leerDecimal(String texto, String campo) {
        try {
            return new BigDecimal(texto.trim().replace(",", "."));
        } catch (RuntimeException e) {
            throw new com.desarrollo.reposys.service.ReglaNegocioException("El campo \"" + campo + "\" debe ser un número.");
        }
    }
}
