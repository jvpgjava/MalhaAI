package br.edu.malhaai.infrastructure.adapter.out.persistence.repository;

import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.OfertaSemestralJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface OfertaSemestralJpaRepository extends JpaRepository<OfertaSemestralJpaEntity, Long> {

    List<OfertaSemestralJpaEntity> findBySemestreInOrderByDisciplinaIdAsc(Collection<String> semestres);

    Optional<OfertaSemestralJpaEntity> findByDisciplinaIdAndSemestreIn(Long disciplinaId, Collection<String> semestres);

    @Query("SELECT o.disciplinaId FROM OfertaSemestralJpaEntity o WHERE o.ofertada = true AND o.semestre IN :semestres")
    Set<Long> findDisciplinaIdsOfertadasBySemestreIn(@Param("semestres") Collection<String> semestres);

    @Query("SELECT DISTINCT o.disciplinaId FROM OfertaSemestralJpaEntity o WHERE o.ofertada = true")
    Set<Long> findAllDisciplinaIdsOfertadas();

    @Query("SELECT DISTINCT o.semestre FROM OfertaSemestralJpaEntity o ORDER BY o.semestre ASC")
    List<String> findDistinctSemestres();
}
