package com.ideiasdesucesso.exception;

import java.time.Instant;

/**
 * Envelope padrão de erro retornado pela API.
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path) {
}
