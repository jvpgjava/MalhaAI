package br.edu.malhaai.infrastructure.adapter.out.persistence;

import br.edu.malhaai.application.port.out.PreRequisitoRepositoryPort;
import br.edu.malhaai.domain.model.PreRequisito;
import br.edu.malhaai.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import br.edu.malhaai.infrastructure.adapter.out.persistence.repository.PreRequisitoJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PreRequisitoRepositoryAdapter implements PreRequisitoRepositoryPort {

    private final PreRequisitoJpaRepository jpaRepository;

    public PreRequisitoRepositoryAdapter(PreRequisitoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<PreRequisito> findAll() {
        return jpaRepository.findAll().stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByDisciplinaIdAndPreRequisitoId(Long disciplinaId, Long preRequisitoId) {
        return jpaRepository.existsByDisciplinaIdAndPreRequisitoId(disciplinaId, preRequisitoId);
    }

    @Override
    public PreRequisito save(PreRequisito preRequisito) {
        return PersistenceMapper.toDomain(jpaRepository.save(PersistenceMapper.toEntity(preRequisito)));
    }
}
