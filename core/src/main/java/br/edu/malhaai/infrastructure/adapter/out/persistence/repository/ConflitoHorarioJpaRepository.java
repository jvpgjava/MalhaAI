package br.edu.malhaai.infrastructure.adapter.out.persistence.repository;

import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.ConflitoHorarioJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ConflitoHorarioJpaRepository extends JpaRepository<ConflitoHorarioJpaEntity, Long> {

    List<ConflitoHorarioJpaEntity> findBySemestreIn(Collection<String> semestres);
}
