package br.edu.malhaai.infrastructure.adapter.out.persistence;

import br.edu.malhaai.application.port.out.OfertaSemestralRepositoryPort;
import br.edu.malhaai.domain.model.OfertaSemestral;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.OfertaSemestralJpaEntity;
import br.edu.malhaai.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import br.edu.malhaai.infrastructure.adapter.out.persistence.repository.OfertaSemestralJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class OfertaSemestralRepositoryAdapter implements OfertaSemestralRepositoryPort {

    private final OfertaSemestralJpaRepository jpaRepository;

    public OfertaSemestralRepositoryAdapter(OfertaSemestralJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<OfertaSemestral> findBySemestre(Semestre semestre) {
        return jpaRepository.findBySemestreInOrderByDisciplinaIdAsc(semestre.variantes()).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Set<Long> findDisciplinaIdsOfertadas(Optional<Semestre> semestre) {
        if (semestre == null || semestre.isEmpty()) {
            return jpaRepository.findAllDisciplinaIdsOfertadas();
        }
        return jpaRepository.findDisciplinaIdsOfertadasBySemestreIn(semestre.get().variantes());
    }

    @Override
    public List<String> findSemestresDisponiveis() {
        return jpaRepository.findDistinctSemestres().stream()
                .map(raw -> Semestre.de(raw).valor())
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    @Transactional
    public OfertaSemestral save(OfertaSemestral oferta) {
        Optional<OfertaSemestralJpaEntity> existente = jpaRepository
                .findByDisciplinaIdAndSemestreIn(oferta.disciplinaId(), oferta.semestre().variantes());
        if (existente.isPresent()) {
            OfertaSemestralJpaEntity entity = existente.get();
            entity.atualizar(oferta.vagas(), oferta.ofertada());
            return PersistenceMapper.toDomain(jpaRepository.save(entity));
        }
        return PersistenceMapper.toDomain(jpaRepository.save(PersistenceMapper.toEntity(oferta)));
    }
}
