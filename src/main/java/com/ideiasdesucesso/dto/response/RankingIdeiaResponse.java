package com.ideiasdesucesso.dto.response;

import com.ideiasdesucesso.model.Ideia;

import java.util.UUID;

public record RankingIdeiaResponse(
        int posicao,
        UUID id,
        String titulo,
        AutorResponse autor,
        int totalVotos) {

    public static RankingIdeiaResponse of(int posicao, Ideia ideia) {
        return new RankingIdeiaResponse(
                posicao,
                ideia.getId(),
                ideia.getTitulo(),
                AutorResponse.from(ideia.getAutor()),
                ideia.getTotalVotos());
    }
}
