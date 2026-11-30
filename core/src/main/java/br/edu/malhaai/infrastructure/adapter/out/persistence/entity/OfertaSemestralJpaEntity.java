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
        name = "oferta_semestral",
        uniqueConstraints = @UniqueConstraint(columnNames = {"disciplina_id", "semestre"})
)
public class OfertaSemestralJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "disciplina_id", nullable = false)
    private Long disciplinaId;

    @Column(nullable = false, length = 32)
    private String semestre;

    @Column(nullable = false)
    private int vagas;

    @Column(nullable = false)
    private boolean ofertada;

    protected OfertaSemestralJpaEntity() {
    }

    public OfertaSemestralJpaEntity(Long id, Long disciplinaId, String semestre, int vagas, boolean ofertada) {
        this.id = id;
        this.disciplinaId = disciplinaId;
        this.semestre = semestre;
        this.vagas = vagas;
        this.ofertada = ofertada;
    }

    public Long getId() {
        return id;
    }

    public Long getDisciplinaId() {
        return disciplinaId;
    }

    public String getSemestre() {
        return semestre;
    }

    public int getVagas() {
        return vagas;
    }

    public boolean isOfertada() {
        return ofertada;
    }

    public void atualizar(int vagas, boolean ofertada) {
        this.vagas = vagas;
        this.ofertada = ofertada;
    }
}
