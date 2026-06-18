package com.ideiasdesucesso.unit.service;

import com.ideiasdesucesso.dto.request.CriarIdeiaRequest;
import com.ideiasdesucesso.dto.response.IdeiaResponse;
import com.ideiasdesucesso.exception.OwnershipException;
import com.ideiasdesucesso.exception.ResourceNotFoundException;
import com.ideiasdesucesso.model.Ideia;
import com.ideiasdesucesso.model.Usuario;
import com.ideiasdesucesso.repository.IdeiaRepository;
import com.ideiasdesucesso.repository.UsuarioRepository;
import com.ideiasdesucesso.service.IdeiaService;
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
class IdeiaServiceTest {

    @Mock
    private IdeiaRepository ideiaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private IdeiaService ideiaService;

    private Usuario usuarioComId(String nome, UUID id) {
        Usuario usuario = new Usuario(nome, nome.toLowerCase() + "@email.com", "hash");
        ReflectionTestUtils.setField(usuario, "id", id);
        return usuario;
    }

    @Test
    void criarIdeiaComDadosValidosRetornaResponse() {
        UUID autorId = UUID.randomUUID();
        Usuario autor = usuarioComId("Maria", autorId);
        when(usuarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(ideiaRepository.save(any(Ideia.class))).thenAnswer(inv -> inv.getArgument(0));

        CriarIdeiaRequest request = new CriarIdeiaRequest("Titulo valido", "Descricao com mais de vinte caracteres");
        IdeiaResponse response = ideiaService.criar(autorId, request);

        assertThat(response.titulo()).isEqualTo("Titulo valido");
        assertThat(response.autor().id()).isEqualTo(autorId);
        assertThat(response.totalVotos()).isZero();
    }

    @Test
    void criarIdeiaComUsuarioInexistenteLancaExcecao() {
        UUID autorId = UUID.randomUUID();
        when(usuarioRepository.findById(autorId)).thenReturn(Optional.empty());

        CriarIdeiaRequest request = new CriarIdeiaRequest("Titulo valido", "Descricao com mais de vinte caracteres");
        assertThatThrownBy(() -> ideiaService.criar(autorId, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void buscarPorIdInexistenteLancaExcecao() {
        UUID id = UUID.randomUUID();
        when(ideiaRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ideiaService.buscarPorId(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removerComoDonoExecutaSemErro() {
        UUID donoId = UUID.randomUUID();
        UUID ideiaId = UUID.randomUUID();
        Usuario dono = usuarioComId("Maria", donoId);
        Ideia ideia = new Ideia("Titulo", "Descricao", dono);
        ReflectionTestUtils.setField(ideia, "id", ideiaId);
        when(ideiaRepository.findById(ideiaId)).thenReturn(Optional.of(ideia));

        ideiaService.remover(ideiaId, donoId);

        verify(ideiaRepository).delete(ideia);
    }

    @Test
    void removerDeOutroUsuarioLancaExcecao() {
        UUID donoId = UUID.randomUUID();
        UUID outroId = UUID.randomUUID();
        UUID ideiaId = UUID.randomUUID();
        Usuario dono = usuarioComId("Maria", donoId);
        Ideia ideia = new Ideia("Titulo", "Descricao", dono);
        ReflectionTestUtils.setField(ideia, "id", ideiaId);
        when(ideiaRepository.findById(ideiaId)).thenReturn(Optional.of(ideia));

        assertThatThrownBy(() -> ideiaService.remover(ideiaId, outroId))
                .isInstanceOf(OwnershipException.class);
        verify(ideiaRepository, never()).delete(any());
    }
}
