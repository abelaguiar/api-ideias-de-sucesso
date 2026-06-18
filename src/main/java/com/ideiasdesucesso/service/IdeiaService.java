package com.ideiasdesucesso.service;

import com.ideiasdesucesso.dto.request.CriarIdeiaRequest;
import com.ideiasdesucesso.dto.response.IdeiaResponse;
import com.ideiasdesucesso.dto.response.PageResponse;
import com.ideiasdesucesso.exception.OwnershipException;
import com.ideiasdesucesso.exception.ResourceNotFoundException;
import com.ideiasdesucesso.model.Ideia;
import com.ideiasdesucesso.model.Usuario;
import com.ideiasdesucesso.repository.IdeiaRepository;
import com.ideiasdesucesso.repository.UsuarioRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class IdeiaService {

    private final IdeiaRepository ideiaRepository;
    private final UsuarioRepository usuarioRepository;

    public IdeiaService(IdeiaRepository ideiaRepository, UsuarioRepository usuarioRepository) {
        this.ideiaRepository = ideiaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public IdeiaResponse criar(UUID autorId, CriarIdeiaRequest request) {
        Usuario autor = usuarioRepository.findById(autorId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + autorId));
        Ideia ideia = new Ideia(request.titulo(), request.descricao(), autor);
        return IdeiaResponse.from(ideiaRepository.save(ideia));
    }

    @Transactional(readOnly = true)
    public PageResponse<IdeiaResponse> listar(Pageable pageable) {
        return PageResponse.from(ideiaRepository.findAll(pageable), IdeiaResponse::from);
    }

    @Transactional(readOnly = true)
    public IdeiaResponse buscarPorId(UUID id) {
        return IdeiaResponse.from(carregar(id));
    }

    @Transactional
    public void remover(UUID id, UUID solicitanteId) {
        Ideia ideia = carregar(id);
        if (!ideia.getAutor().getId().equals(solicitanteId)) {
            throw new OwnershipException("Você só pode remover ideias que você criou");
        }
        ideiaRepository.delete(ideia);
    }

    private Ideia carregar(UUID id) {
        return ideiaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ideia com id '" + id + "' não encontrada"));
    }
}
