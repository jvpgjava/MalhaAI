package br.edu.malhaai.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "pre_requisito",
        uniqueConstraints = @UniqueConstraint(columnNames = {"disciplina_id", "pre_requisito_id"})
)
public class PreRequisitoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "disciplina_id", nullable = false)
    private Long disciplinaId;

    @Column(name = "pre_requisito_id", nullable = false)
    private Long preRequisitoId;

    protected PreRequisitoJpaEntity() {
    }

    public PreRequisitoJpaEntity(Long id, Long disciplinaId, Long preRequisitoId) {
        this.id = id;
        this.disciplinaId = disciplinaId;
        this.preRequisitoId = preRequisitoId;
    }

    public Long getId() {
        return id;
    }

    public Long getDisciplinaId() {
        return disciplinaId;
    }

    public Long getPreRequisitoId() {
        return preRequisitoId;
    }
}
