package com.ideiasdesucesso.repository.projection;

import java.util.UUID;

/**
 * Projeção usada pela query de ranking de usuários contribuintes.
 */
public interface RankingUsuarioProjection {

    UUID getId();

    String getNome();

    long getTotalIdeias();

    long getTotalVotosRecebidos();
}
