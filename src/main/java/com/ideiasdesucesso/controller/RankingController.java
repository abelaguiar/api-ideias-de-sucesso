package com.ideiasdesucesso.controller;

import com.ideiasdesucesso.dto.response.RankingIdeiaResponse;
import com.ideiasdesucesso.dto.response.RankingUsuarioResponse;
import com.ideiasdesucesso.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ranking")
@Tag(name = "Ranking", description = "Rankings de ideias mais votadas e usuários contribuintes")
@SecurityRequirements
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping("/ideias")
    @Operation(summary = "Retorna as ideias mais votadas")
    public ResponseEntity<List<RankingIdeiaResponse>> rankingIdeias(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(rankingService.rankingIdeias(limit));
    }

    @GetMapping("/usuarios")
    @Operation(summary = "Retorna os usuários que mais receberam votos")
    public ResponseEntity<List<RankingUsuarioResponse>> rankingUsuarios(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(rankingService.rankingUsuarios(limit));
    }
}
