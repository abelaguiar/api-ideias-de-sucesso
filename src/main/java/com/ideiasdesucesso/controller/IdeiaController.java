package com.ideiasdesucesso.controller;

import com.ideiasdesucesso.dto.request.CriarIdeiaRequest;
import com.ideiasdesucesso.dto.response.IdeiaResponse;
import com.ideiasdesucesso.dto.response.PageResponse;
import com.ideiasdesucesso.dto.response.VotoResponse;
import com.ideiasdesucesso.security.UsuarioAutenticado;
import com.ideiasdesucesso.service.IdeiaService;
import com.ideiasdesucesso.service.VotoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ideias")
@Tag(name = "Ideias", description = "Cadastro, listagem, votação e remoção de ideias")
public class IdeiaController {

    private final IdeiaService ideiaService;
    private final VotoService votoService;

    public IdeiaController(IdeiaService ideiaService, VotoService votoService) {
        this.ideiaService = ideiaService;
        this.votoService = votoService;
    }

    @PostMapping
    @Operation(summary = "Cria uma nova ideia (requer autenticação)")
    public ResponseEntity<IdeiaResponse> criar(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody CriarIdeiaRequest request) {
        IdeiaResponse response = ideiaService.criar(usuario.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Lista ideias com paginação")
    @SecurityRequirements
    public ResponseEntity<PageResponse<IdeiaResponse>> listar(
            @PageableDefault(size = 10, sort = "criadoEm") Pageable pageable) {
        return ResponseEntity.ok(ideiaService.listar(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retorna os detalhes de uma ideia")
    @SecurityRequirements
    public ResponseEntity<IdeiaResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(ideiaService.buscarPorId(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma ideia (somente o dono)")
    public ResponseEntity<Void> remover(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable UUID id) {
        ideiaService.remover(id, usuario.getId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/votar")
    @Operation(summary = "Registra o voto do usuário autenticado na ideia")
    public ResponseEntity<VotoResponse> votar(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable UUID id) {
        return ResponseEntity.ok(votoService.votar(id, usuario.getId()));
    }
}
