package com.ideiasdesucesso.dto.response;

import com.ideiasdesucesso.model.Ideia;

import java.time.Instant;
import java.util.UUID;

public record IdeiaResponse(
        UUID id,
        String titulo,
        String descricao,
        AutorResponse autor,
        int totalVotos,
        Instant criadoEm) {

    public static IdeiaResponse from(Ideia ideia) {
        return new IdeiaResponse(
                ideia.getId(),
                ideia.getTitulo(),
                ideia.getDescricao(),
                AutorResponse.from(ideia.getAutor()),
                ideia.getTotalVotos(),
                ideia.getCriadoEm());
    }
}
