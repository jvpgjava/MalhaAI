package br.edu.malhaai.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "disciplina")
public class DisciplinaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(name = "semestre_sugerido", nullable = false)
    private int semestreSugerido;

    @Column(name = "carga_horaria", nullable = false)
    private int cargaHoraria;

    protected DisciplinaJpaEntity() {
    }

    public DisciplinaJpaEntity(Long id, String nome, int semestreSugerido, int cargaHoraria) {
        this.id = id;
        this.nome = nome;
        this.semestreSugerido = semestreSugerido;
        this.cargaHoraria = cargaHoraria;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getSemestreSugerido() {
        return semestreSugerido;
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }
}
