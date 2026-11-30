package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.GerenciarOfertaUseCase;
import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.application.port.out.OfertaSemestralRepositoryPort;
import br.edu.malhaai.domain.exception.DisciplinaNaoEncontradaException;
import br.edu.malhaai.domain.model.OfertaSemestral;
import br.edu.malhaai.domain.model.Semestre;

import java.util.List;
import java.util.Objects;

public final class GerenciarOfertaService implements GerenciarOfertaUseCase {

    private final OfertaSemestralRepositoryPort ofertaRepository;
    private final DisciplinaRepositoryPort disciplinaRepository;

    public GerenciarOfertaService(
            OfertaSemestralRepositoryPort ofertaRepository,
            DisciplinaRepositoryPort disciplinaRepository
    ) {
        this.ofertaRepository = Objects.requireNonNull(ofertaRepository);
        this.disciplinaRepository = Objects.requireNonNull(disciplinaRepository);
    }

    @Override
    public List<OfertaSemestral> listarPorSemestre(Semestre semestre) {
        Objects.requireNonNull(semestre, "semestre é obrigatório");
        return ofertaRepository.findBySemestre(semestre);
    }

    @Override
    public List<String> listarSemestresDisponiveis() {
        List<String> cadastrados = ofertaRepository.findSemestresDisponiveis();
        return cadastrados.isEmpty() ? Semestre.presets() : cadastrados;
    }

    @Override
    public OfertaSemestral salvarOferta(SalvarOfertaCommand command) {
        Objects.requireNonNull(command, "command é obrigatório");
        if (!disciplinaRepository.existsById(command.disciplinaId())) {
            throw new DisciplinaNaoEncontradaException(command.disciplinaId());
        }
        OfertaSemestral oferta = OfertaSemestral.nova(
                command.disciplinaId(),
                command.semestre(),
                command.vagas(),
                command.ofertada()
        );
        return ofertaRepository.save(oferta);
    }
}
