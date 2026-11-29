package com.desarrollo.reposys.service;

/** Error de validación que se muestra tal cual al usuario (no es un fallo técnico). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
