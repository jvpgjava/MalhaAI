package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.application.port.out.OfertaSemestralRepositoryPort;
import br.edu.malhaai.application.port.out.PreRequisitoRepositoryPort;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.model.PreRequisito;
import br.edu.malhaai.domain.model.Semestre;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class ObterGrafoService implements ObterGrafoUseCase {

    private final DisciplinaRepositoryPort disciplinaRepository;
    private final PreRequisitoRepositoryPort preRequisitoRepository;
    private final OfertaSemestralRepositoryPort ofertaRepository;

    public ObterGrafoService(
            DisciplinaRepositoryPort disciplinaRepository,
            PreRequisitoRepositoryPort preRequisitoRepository,
            OfertaSemestralRepositoryPort ofertaRepository
    ) {
        this.disciplinaRepository = Objects.requireNonNull(disciplinaRepository);
        this.preRequisitoRepository = Objects.requireNonNull(preRequisitoRepository);
        this.ofertaRepository = Objects.requireNonNull(ofertaRepository);
    }

    @Override
    public GrafoCurricular executar(Optional<Semestre> semestreOferta) {
        GrafoCurricular grafo = new GrafoCurricular();
        for (Disciplina disciplina : disciplinaRepository.findAll()) {
            grafo.adicionarDisciplina(disciplina);
        }
        for (PreRequisito aresta : preRequisitoRepository.findAll()) {
            if (grafo.contemDisciplina(aresta.preRequisitoId()) && grafo.contemDisciplina(aresta.disciplinaId())) {
                grafo.adicionarAresta(aresta.preRequisitoId(), aresta.disciplinaId());
            }
        }
        if (semestreOferta != null && semestreOferta.isPresent()) {
            Set<Long> ofertadas = ofertaRepository.findDisciplinaIdsOfertadas(semestreOferta);
            return grafo.filtrarPorOfertadas(ofertadas);
        }
        return grafo;
    }
}
