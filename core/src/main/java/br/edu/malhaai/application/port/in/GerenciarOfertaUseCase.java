package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.OfertaSemestral;
import br.edu.malhaai.domain.model.Semestre;

import java.util.List;

public interface GerenciarOfertaUseCase {

    record SalvarOfertaCommand(Long disciplinaId, Semestre semestre, int vagas, boolean ofertada) {
    }

    List<OfertaSemestral> listarPorSemestre(Semestre semestre);

    List<String> listarSemestresDisponiveis();

    OfertaSemestral salvarOferta(SalvarOfertaCommand command);
}
