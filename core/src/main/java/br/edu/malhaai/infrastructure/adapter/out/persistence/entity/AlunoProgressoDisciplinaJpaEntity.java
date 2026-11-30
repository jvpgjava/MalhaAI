package br.edu.malhaai.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "aluno_progresso_disciplina")
@IdClass(AlunoProgressoId.class)
public class AlunoProgressoDisciplinaJpaEntity {

    @Id
    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Id
    @Column(name = "disciplina_id", nullable = false)
    private Long disciplinaId;

    protected AlunoProgressoDisciplinaJpaEntity() {
    }

    public AlunoProgressoDisciplinaJpaEntity(UUID usuarioId, Long disciplinaId) {
        this.usuarioId = usuarioId;
        this.disciplinaId = disciplinaId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public Long getDisciplinaId() {
        return disciplinaId;
    }
}
