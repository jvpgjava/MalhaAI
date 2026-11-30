package br.edu.malhaai.infrastructure.adapter.out.persistence;

import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import br.edu.malhaai.infrastructure.adapter.out.persistence.repository.DisciplinaJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class DisciplinaRepositoryAdapter implements DisciplinaRepositoryPort {

    private final DisciplinaJpaRepository jpaRepository;

    public DisciplinaRepositoryAdapter(DisciplinaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Disciplina> findAll() {
        return jpaRepository.findAllByOrderBySemestreSugeridoAscIdAsc().stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Disciplina> findById(Long id) {
        return jpaRepository.findById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public Set<Long> findAllIds() {
        return jpaRepository.findAllIds();
    }

    @Override
    public Disciplina save(Disciplina disciplina) {
        return PersistenceMapper.toDomain(jpaRepository.save(PersistenceMapper.toEntity(disciplina)));
    }
}
