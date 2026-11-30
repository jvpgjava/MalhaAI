package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.PreRequisito;

import java.util.List;

public interface GerenciarMatrizUseCase {

    record CriarDisciplinaCommand(String nome, int semestreSugerido, int cargaHoraria) {
    }

    record CriarPreRequisitoCommand(Long disciplinaId, Long preRequisitoId) {
    }

    List<Disciplina> listarDisciplinas();

    Disciplina criarDisciplina(CriarDisciplinaCommand command);

    PreRequisito criarPreRequisito(CriarPreRequisitoCommand command);
}
