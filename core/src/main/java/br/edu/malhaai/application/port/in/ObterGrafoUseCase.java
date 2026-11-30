package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.model.Semestre;

import java.util.Optional;

public interface ObterGrafoUseCase {

    GrafoCurricular executar(Optional<Semestre> semestreOferta);
}
