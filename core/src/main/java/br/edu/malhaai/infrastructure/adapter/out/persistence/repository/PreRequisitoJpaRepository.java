package br.edu.malhaai.infrastructure.adapter.out.persistence.repository;

import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.PreRequisitoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreRequisitoJpaRepository extends JpaRepository<PreRequisitoJpaEntity, Long> {

    boolean existsByDisciplinaIdAndPreRequisitoId(Long disciplinaId, Long preRequisitoId);
}
