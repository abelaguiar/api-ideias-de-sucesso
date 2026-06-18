package com.ideiasdesucesso.unit.service;

import com.ideiasdesucesso.dto.response.RankingIdeiaResponse;
import com.ideiasdesucesso.dto.response.RankingUsuarioResponse;
import com.ideiasdesucesso.model.Ideia;
import com.ideiasdesucesso.model.Usuario;
import com.ideiasdesucesso.repository.IdeiaRepository;
import com.ideiasdesucesso.repository.UsuarioRepository;
import com.ideiasdesucesso.repository.projection.RankingUsuarioProjection;
import com.ideiasdesucesso.service.RankingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RankingServiceTest {

    @Mock
    private IdeiaRepository ideiaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private RankingService rankingService;

    private Ideia ideiaComVotos(String titulo, int votos) {
        Usuario autor = new Usuario("Autor", titulo + "@email.com", "hash");
        ReflectionTestUtils.setField(autor, "id", UUID.randomUUID());
        Ideia ideia = new Ideia(titulo, "Descricao", autor);
        ReflectionTestUtils.setField(ideia, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(ideia, "totalVotos", votos);
        return ideia;
    }

    @Test
    void rankingIdeiasAtribuiPosicoesEmOrdem() {
        when(ideiaRepository.findAllByOrderByTotalVotosDescCriadoEmAsc(any(Pageable.class)))
                .thenReturn(List.of(ideiaComVotos("Primeira", 10), ideiaComVotos("Segunda", 5)));

        List<RankingIdeiaResponse> ranking = rankingService.rankingIdeias(10);

        assertThat(ranking).hasSize(2);
        assertThat(ranking.get(0).posicao()).isEqualTo(1);
        assertThat(ranking.get(0).totalVotos()).isEqualTo(10);
        assertThat(ranking.get(1).posicao()).isEqualTo(2);
    }

    @Test
    void rankingIdeiasSemDadosRetornaListaVazia() {
        when(ideiaRepository.findAllByOrderByTotalVotosDescCriadoEmAsc(any(Pageable.class)))
                .thenReturn(List.of());

        assertThat(rankingService.rankingIdeias(10)).isEmpty();
    }

    @Test
    void rankingUsuariosOrdenadoPorVotosRecebidos() {
        RankingUsuarioProjection p1 = projection("Maria", 5, 87);
        RankingUsuarioProjection p2 = projection("Joao", 2, 30);
        when(usuarioRepository.rankingContribuintes(any(Pageable.class)))
                .thenReturn(List.of(p1, p2));

        List<RankingUsuarioResponse> ranking = rankingService.rankingUsuarios(10);

        assertThat(ranking).hasSize(2);
        assertThat(ranking.get(0).posicao()).isEqualTo(1);
        assertThat(ranking.get(0).nome()).isEqualTo("Maria");
        assertThat(ranking.get(0).totalVotosRecebidos()).isEqualTo(87);
    }

    private RankingUsuarioProjection projection(String nome, long ideias, long votos) {
        return new RankingUsuarioProjection() {
            @Override
            public UUID getId() {
                return UUID.randomUUID();
            }

            @Override
            public String getNome() {
                return nome;
            }

            @Override
            public long getTotalIdeias() {
                return ideias;
            }

            @Override
            public long getTotalVotosRecebidos() {
                return votos;
            }
        };
    }
}
