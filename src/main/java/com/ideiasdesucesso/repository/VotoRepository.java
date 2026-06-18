package com.ideiasdesucesso.repository;

import com.ideiasdesucesso.model.Voto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VotoRepository extends JpaRepository<Voto, UUID> {

    boolean existsByUsuarioIdAndIdeiaId(UUID usuarioId, UUID ideiaId);
}
