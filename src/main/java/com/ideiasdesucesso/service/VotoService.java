package com.ideiasdesucesso.service;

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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class VotoService {

    private final VotoRepository votoRepository;
    private final IdeiaRepository ideiaRepository;
    private final UsuarioRepository usuarioRepository;

    public VotoService(VotoRepository votoRepository,
                       IdeiaRepository ideiaRepository,
                       UsuarioRepository usuarioRepository) {
        this.votoRepository = votoRepository;
        this.ideiaRepository = ideiaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public VotoResponse votar(UUID ideiaId, UUID votanteId) {
        Ideia ideia = ideiaRepository.findById(ideiaId)
                .orElseThrow(() -> new ResourceNotFoundException("Ideia com id '" + ideiaId + "' não encontrada"));

        if (ideia.getAutor().getId().equals(votanteId)) {
            throw new SelfVoteException("Não é permitido votar na própria ideia");
        }

        if (votoRepository.existsByUsuarioIdAndIdeiaId(votanteId, ideiaId)) {
            throw new DuplicateVoteException("Você já votou nesta ideia");
        }

        Usuario votante = usuarioRepository.findById(votanteId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + votanteId));

        try {
            votoRepository.save(new Voto(votante, ideia));
        } catch (DataIntegrityViolationException e) {
            // Protege contra corrida: constraint UNIQUE garante unicidade no banco
            throw new DuplicateVoteException("Você já votou nesta ideia");
        }

        ideia.incrementarVotos();
        ideiaRepository.save(ideia);

        return VotoResponse.sucesso(ideiaId, ideia.getTotalVotos());
    }
}
