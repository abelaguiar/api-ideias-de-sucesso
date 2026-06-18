package com.ideiasdesucesso.dto.response;

import java.time.Instant;

public record TokenResponse(
        String token,
        String tipo,
        Instant expiracao,
        AutorResponse usuario) {

    public static TokenResponse bearer(String token, Instant expiracao, AutorResponse usuario) {
        return new TokenResponse(token, "Bearer", expiracao, usuario);
    }
}
