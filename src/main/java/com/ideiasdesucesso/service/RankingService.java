package com.ideiasdesucesso.service;

import com.ideiasdesucesso.dto.response.RankingIdeiaResponse;
import com.ideiasdesucesso.dto.response.RankingUsuarioResponse;
import com.ideiasdesucesso.model.Ideia;
import com.ideiasdesucesso.repository.IdeiaRepository;
import com.ideiasdesucesso.repository.UsuarioRepository;
import com.ideiasdesucesso.repository.projection.RankingUsuarioProjection;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RankingService {

    private static final int LIMITE_MAXIMO = 50;

    private final IdeiaRepository ideiaRepository;
    private final UsuarioRepository usuarioRepository;

    public RankingService(IdeiaRepository ideiaRepository, UsuarioRepository usuarioRepository) {
        this.ideiaRepository = ideiaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<RankingIdeiaResponse> rankingIdeias(int limit) {
        int tamanho = normalizar(limit);
        List<Ideia> ideias = ideiaRepository.findAllByOrderByTotalVotosDescCriadoEmAsc(PageRequest.of(0, tamanho));
        List<RankingIdeiaResponse> resultado = new java.util.ArrayList<>(ideias.size());
        for (int i = 0; i < ideias.size(); i++) {
            resultado.add(RankingIdeiaResponse.of(i + 1, ideias.get(i)));
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<RankingUsuarioResponse> rankingUsuarios(int limit) {
        int tamanho = normalizar(limit);
        List<RankingUsuarioProjection> usuarios = usuarioRepository.rankingContribuintes(PageRequest.of(0, tamanho));
        List<RankingUsuarioResponse> resultado = new java.util.ArrayList<>(usuarios.size());
        for (int i = 0; i < usuarios.size(); i++) {
            resultado.add(RankingUsuarioResponse.of(i + 1, usuarios.get(i)));
        }
        return resultado;
    }

    private int normalizar(int limit) {
        if (limit < 1) {
            return 1;
        }
        return Math.min(limit, LIMITE_MAXIMO);
    }
}
