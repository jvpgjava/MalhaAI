package br.edu.malhaai.infrastructure.adapter.out.persistence.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class AlunoProgressoId implements Serializable {

    private UUID usuarioId;
    private Long disciplinaId;

    public AlunoProgressoId() {
    }

    public AlunoProgressoId(UUID usuarioId, Long disciplinaId) {
        this.usuarioId = usuarioId;
        this.disciplinaId = disciplinaId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AlunoProgressoId that)) {
            return false;
        }
        return Objects.equals(usuarioId, that.usuarioId) && Objects.equals(disciplinaId, that.disciplinaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, disciplinaId);
    }
}
