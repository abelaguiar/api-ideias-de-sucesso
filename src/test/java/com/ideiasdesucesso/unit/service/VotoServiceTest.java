package com.ideiasdesucesso.unit.service;

import com.ideiasdesucesso.dto.response.VotoResponse;
import com.ideiasdesucesso.exception.DuplicateVoteException;
import com.ideiasdesucesso.exception.ResourceNotFoundException;
import com.ideiasdesucesso.exception.SelfVoteException;
import com.ideiasdesucesso.model.Ideia;
import com.ideiasdesucesso.model.Usuario;
import com.ideiasdesucesso.model.Voto;
import com.ideiasdesucesso.repository.IdeiaRepository;
import com.ideiasdesucesso.repository.UsuarioRepository;
import com.ideiasdesucesso.repository.VotoRepository;
import com.ideiasdesucesso.service.VotoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VotoServiceTest {

    @Mock
    private VotoRepository votoRepository;
    @Mock
    private IdeiaRepository ideiaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private VotoService votoService;

    private Usuario usuarioComId(String nome, UUID id) {
        Usuario usuario = new Usuario(nome, nome.toLowerCase() + "@email.com", "hash");
        ReflectionTestUtils.setField(usuario, "id", id);
        return usuario;
    }

    private Ideia ideiaComId(Usuario autor, UUID id) {
        Ideia ideia = new Ideia("Titulo", "Descricao", autor);
        ReflectionTestUtils.setField(ideia, "id", id);
        return ideia;
    }

    @Test
    void votarEmIdeiaValidaIncrementaVotos() {
        UUID autorId = UUID.randomUUID();
        UUID votanteId = UUID.randomUUID();
        UUID ideiaId = UUID.randomUUID();
        Usuario autor = usuarioComId("Autor", autorId);
        Usuario votante = usuarioComId("Votante", votanteId);
        Ideia ideia = ideiaComId(autor, ideiaId);

        when(ideiaRepository.findById(ideiaId)).thenReturn(Optional.of(ideia));
        when(votoRepository.existsByUsuarioIdAndIdeiaId(votanteId, ideiaId)).thenReturn(false);
        when(usuarioRepository.findById(votanteId)).thenReturn(Optional.of(votante));

        VotoResponse response = votoService.votar(ideiaId, votanteId);

        assertThat(response.totalVotos()).isEqualTo(1);
        assertThat(response.ideiaId()).isEqualTo(ideiaId);
        verify(votoRepository).save(any(Voto.class));
    }

    @Test
    void votarNaPropriaIdeiaLancaExcecao() {
        UUID autorId = UUID.randomUUID();
        UUID ideiaId = UUID.randomUUID();
        Usuario autor = usuarioComId("Autor", autorId);
        Ideia ideia = ideiaComId(autor, ideiaId);
        when(ideiaRepository.findById(ideiaId)).thenReturn(Optional.of(ideia));

        assertThatThrownBy(() -> votoService.votar(ideiaId, autorId))
                .isInstanceOf(SelfVoteException.class);
        verify(votoRepository, never()).save(any());
    }

    @Test
    void votarDuasVezesLancaExcecao() {
        UUID autorId = UUID.randomUUID();
        UUID votanteId = UUID.randomUUID();
        UUID ideiaId = UUID.randomUUID();
        Usuario autor = usuarioComId("Autor", autorId);
        Ideia ideia = ideiaComId(autor, ideiaId);
        when(ideiaRepository.findById(ideiaId)).thenReturn(Optional.of(ideia));
        when(votoRepository.existsByUsuarioIdAndIdeiaId(votanteId, ideiaId)).thenReturn(true);

        assertThatThrownBy(() -> votoService.votar(ideiaId, votanteId))
                .isInstanceOf(DuplicateVoteException.class);
        verify(votoRepository, never()).save(any());
    }

    @Test
    void votarEmIdeiaInexistenteLancaExcecao() {
        UUID ideiaId = UUID.randomUUID();
        when(ideiaRepository.findById(ideiaId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> votoService.votar(ideiaId, UUID.randomUUID()))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
