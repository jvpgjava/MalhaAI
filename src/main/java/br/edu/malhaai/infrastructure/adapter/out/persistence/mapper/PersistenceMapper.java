package br.edu.malhaai.infrastructure.adapter.out.persistence.mapper;

import br.edu.malhaai.domain.model.ConflitoHorario;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.Email;
import br.edu.malhaai.domain.model.OfertaSemestral;
import br.edu.malhaai.domain.model.PreRequisito;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.domain.model.Usuario;
import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.ConflitoHorarioJpaEntity;
import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.DisciplinaJpaEntity;
import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.OfertaSemestralJpaEntity;
import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.PreRequisitoJpaEntity;
import br.edu.malhaai.infrastructure.adapter.out.persistence.entity.UsuarioJpaEntity;

public final class PersistenceMapper {

    private PersistenceMapper() {
    }

    public static Disciplina toDomain(DisciplinaJpaEntity entity) {
        return new Disciplina(
                entity.getId(),
                entity.getNome(),
                entity.getSemestreSugerido(),
                entity.getCargaHoraria()
        );
    }

    public static DisciplinaJpaEntity toEntity(Disciplina domain) {
        return new DisciplinaJpaEntity(
                domain.id(),
                domain.nome(),
                domain.semestreSugerido(),
                domain.cargaHoraria()
        );
    }

    public static PreRequisito toDomain(PreRequisitoJpaEntity entity) {
        return new PreRequisito(entity.getId(), entity.getDisciplinaId(), entity.getPreRequisitoId());
    }

    public static PreRequisitoJpaEntity toEntity(PreRequisito domain) {
        return new PreRequisitoJpaEntity(domain.id(), domain.disciplinaId(), domain.preRequisitoId());
    }

    public static OfertaSemestral toDomain(OfertaSemestralJpaEntity entity) {
        return new OfertaSemestral(
                entity.getId(),
                entity.getDisciplinaId(),
                Semestre.de(entity.getSemestre()),
                entity.getVagas(),
                entity.isOfertada()
        );
    }

    public static OfertaSemestralJpaEntity toEntity(OfertaSemestral domain) {
        return new OfertaSemestralJpaEntity(
                domain.id(),
                domain.disciplinaId(),
                domain.semestre().valor(),
                domain.vagas(),
                domain.ofertada()
        );
    }

    public static ConflitoHorario toDomain(ConflitoHorarioJpaEntity entity) {
        return new ConflitoHorario(
                entity.getId(),
                entity.getDisciplinaAId(),
                entity.getDisciplinaBId(),
                Semestre.de(entity.getSemestre())
        );
    }

    public static Usuario toDomain(UsuarioJpaEntity entity) {
        return new Usuario(
                entity.getId(),
                Email.de(entity.getEmail()),
                entity.getSenhaHash(),
                entity.getPapel()
        );
    }

    public static UsuarioJpaEntity toEntity(Usuario domain) {
        return new UsuarioJpaEntity(
                domain.id(),
                domain.email().valor(),
                domain.senhaHash(),
                domain.papel()
        );
    }
}
