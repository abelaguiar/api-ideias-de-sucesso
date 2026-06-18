package com.ideiasdesucesso.repository;

import com.ideiasdesucesso.model.Usuario;
import com.ideiasdesucesso.repository.projection.RankingUsuarioProjection;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("""
            SELECT u.id AS id,
                   u.nome AS nome,
                   COUNT(DISTINCT i.id) AS totalIdeias,
                   COALESCE(SUM(i.totalVotos), 0) AS totalVotosRecebidos
            FROM Usuario u
            LEFT JOIN Ideia i ON i.autor = u
            GROUP BY u.id, u.nome
            ORDER BY COALESCE(SUM(i.totalVotos), 0) DESC, COUNT(DISTINCT i.id) DESC
            """)
    List<RankingUsuarioProjection> rankingContribuintes(Pageable pageable);
}
