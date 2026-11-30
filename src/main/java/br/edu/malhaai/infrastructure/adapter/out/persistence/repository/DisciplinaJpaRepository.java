package br.edu.malhaai.infrastructure.adapter.out.persistence.repository;

import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.DisciplinaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;

public interface DisciplinaJpaRepository extends JpaRepository<DisciplinaJpaEntity, Long> {

    List<DisciplinaJpaEntity> findAllByOrderBySemestreSugeridoAscIdAsc();

    @Query("SELECT d.id FROM DisciplinaJpaEntity d")
    Set<Long> findAllIds();
}
