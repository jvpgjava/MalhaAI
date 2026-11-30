package br.edu.malhaai.infrastructure.adapter.out.persistence;

import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.domain.model.AlunoProgresso;
import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.AlunoProgressoDisciplinaJpaEntity;
import br.edu.malhaai.infrastructure.adapter.out.persistence.repository.AlunoProgressoJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class AlunoProgressoRepositoryAdapter implements AlunoProgressoRepositoryPort {

    private final AlunoProgressoJpaRepository jpaRepository;

    public AlunoProgressoRepositoryAdapter(AlunoProgressoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<AlunoProgresso> findByUsuarioId(UUID usuarioId) {
        List<AlunoProgressoDisciplinaJpaEntity> registros = jpaRepository.findByUsuarioId(usuarioId);
        if (registros.isEmpty()) {
            return Optional.empty();
        }
        Set<Long> concluidas = registros.stream()
                .map(AlunoProgressoDisciplinaJpaEntity::getDisciplinaId)
                .collect(Collectors.toSet());
        return Optional.of(new AlunoProgresso(usuarioId, concluidas));
    }

    @Override
    @Transactional
    public AlunoProgresso save(AlunoProgresso progresso) {
        jpaRepository.deleteByUsuarioId(progresso.usuarioId());
        jpaRepository.flush();
        List<AlunoProgressoDisciplinaJpaEntity> novos = progresso.disciplinasConcluidas().stream()
                .map(disciplinaId -> new AlunoProgressoDisciplinaJpaEntity(progresso.usuarioId(), disciplinaId))
                .toList();
        jpaRepository.saveAll(novos);
        return progresso;
    }
}
