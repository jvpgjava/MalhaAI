package br.edu.malhaai.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "conflito_horario")
public class ConflitoHorarioJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "disciplina_a_id", nullable = false)
    private Long disciplinaAId;

    @Column(name = "disciplina_b_id", nullable = false)
    private Long disciplinaBId;

    @Column(nullable = false, length = 32)
    private String semestre;

    protected ConflitoHorarioJpaEntity() {
    }

    public ConflitoHorarioJpaEntity(Long id, Long disciplinaAId, Long disciplinaBId, String semestre) {
        this.id = id;
        this.disciplinaAId = disciplinaAId;
        this.disciplinaBId = disciplinaBId;
        this.semestre = semestre;
    }

    public Long getId() {
        return id;
    }

    public Long getDisciplinaAId() {
        return disciplinaAId;
    }

    public Long getDisciplinaBId() {
        return disciplinaBId;
    }

    public String getSemestre() {
        return semestre;
    }
}
