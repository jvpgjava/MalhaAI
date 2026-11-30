package br.edu.malhaai.infrastructure.adapter.out.persistence.repository;

import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.AlunoProgressoDisciplinaJpaEntity;
import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.AlunoProgressoId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AlunoProgressoJpaRepository extends JpaRepository<AlunoProgressoDisciplinaJpaEntity, AlunoProgressoId> {

    List<AlunoProgressoDisciplinaJpaEntity> findByUsuarioId(UUID usuarioId);

    void deleteByUsuarioId(UUID usuarioId);
}
