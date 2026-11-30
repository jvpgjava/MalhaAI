package br.edu.malhaai.application.port.out;

import br.edu.malhaai.domain.model.OfertaSemestral;
import br.edu.malhaai.domain.model.Semestre;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface OfertaSemestralRepositoryPort {

    List<OfertaSemestral> findBySemestre(Semestre semestre);

    Set<Long> findDisciplinaIdsOfertadas(Optional<Semestre> semestre);

    List<String> findSemestresDisponiveis();

    OfertaSemestral save(OfertaSemestral oferta);
}
