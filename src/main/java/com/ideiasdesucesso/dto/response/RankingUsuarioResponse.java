package com.ideiasdesucesso.dto.response;

import com.ideiasdesucesso.repository.projection.RankingUsuarioProjection;

import java.util.UUID;

public record RankingUsuarioResponse(
        int posicao,
        UUID id,
        String nome,
        long totalIdeias,
        long totalVotosRecebidos) {

    public static RankingUsuarioResponse of(int posicao, RankingUsuarioProjection p) {
        return new RankingUsuarioResponse(
                posicao,
                p.getId(),
                p.getNome(),
                p.getTotalIdeias(),
                p.getTotalVotosRecebidos());
    }
}
