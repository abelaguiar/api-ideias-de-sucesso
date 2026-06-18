package com.ideiasdesucesso.repository;

import com.ideiasdesucesso.model.Ideia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface IdeiaRepository extends JpaRepository<Ideia, UUID> {

    @Override
    @EntityGraph(attributePaths = "autor")
    Page<Ideia> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "autor")
    List<Ideia> findAllByOrderByTotalVotosDescCriadoEmAsc(Pageable pageable);
}
