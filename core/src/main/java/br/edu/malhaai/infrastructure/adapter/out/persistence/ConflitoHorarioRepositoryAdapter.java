package br.edu.malhaai.infrastructure.adapter.out.persistence;

import br.edu.malhaai.application.port.out.ConflitoHorarioRepositoryPort;
import br.edu.malhaai.domain.model.ConflitoHorario;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import br.edu.malhaai.infrastructure.adapter.out.persistence.repository.ConflitoHorarioJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ConflitoHorarioRepositoryAdapter implements ConflitoHorarioRepositoryPort {

    private final ConflitoHorarioJpaRepository jpaRepository;

    public ConflitoHorarioRepositoryAdapter(ConflitoHorarioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<ConflitoHorario> findAll() {
        return jpaRepository.findAll().stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<ConflitoHorario> findBySemestre(Semestre semestre) {
        return jpaRepository.findBySemestreIn(semestre.variantes()).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }
}
