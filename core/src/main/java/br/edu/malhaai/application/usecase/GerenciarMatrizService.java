package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.GerenciarMatrizUseCase;
import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.application.port.out.PreRequisitoRepositoryPort;
import br.edu.malhaai.domain.exception.DisciplinaNaoEncontradaException;
import br.edu.malhaai.domain.exception.PreRequisitoInvalidoException;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.model.PreRequisito;
import br.edu.malhaai.domain.service.OrdenacaoTopologica;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class GerenciarMatrizService implements GerenciarMatrizUseCase {

    private final DisciplinaRepositoryPort disciplinaRepository;
    private final PreRequisitoRepositoryPort preRequisitoRepository;
    private final ObterGrafoUseCase obterGrafoUseCase;
    private final OrdenacaoTopologica ordenacaoTopologica;

    public GerenciarMatrizService(
            DisciplinaRepositoryPort disciplinaRepository,
            PreRequisitoRepositoryPort preRequisitoRepository,
            ObterGrafoUseCase obterGrafoUseCase,
            OrdenacaoTopologica ordenacaoTopologica
    ) {
        this.disciplinaRepository = Objects.requireNonNull(disciplinaRepository);
        this.preRequisitoRepository = Objects.requireNonNull(preRequisitoRepository);
        this.obterGrafoUseCase = Objects.requireNonNull(obterGrafoUseCase);
        this.ordenacaoTopologica = Objects.requireNonNull(ordenacaoTopologica);
    }

    @Override
    public List<Disciplina> listarDisciplinas() {
        return disciplinaRepository.findAll();
    }

    @Override
    public Disciplina criarDisciplina(CriarDisciplinaCommand command) {
        Objects.requireNonNull(command, "command é obrigatório");
        Disciplina nova = Disciplina.nova(command.nome(), command.semestreSugerido(), command.cargaHoraria());
        return disciplinaRepository.save(nova);
    }

    @Override
    public PreRequisito criarPreRequisito(CriarPreRequisitoCommand command) {
        Objects.requireNonNull(command, "command é obrigatório");
        PreRequisito novo = PreRequisito.novo(command.disciplinaId(), command.preRequisitoId());

        if (!disciplinaRepository.existsById(novo.disciplinaId())) {
            throw new DisciplinaNaoEncontradaException(novo.disciplinaId());
        }
        if (!disciplinaRepository.existsById(novo.preRequisitoId())) {
            throw new DisciplinaNaoEncontradaException(novo.preRequisitoId());
        }
        if (preRequisitoRepository.existsByDisciplinaIdAndPreRequisitoId(novo.disciplinaId(), novo.preRequisitoId())) {
            throw new PreRequisitoInvalidoException("Este pré-requisito já está cadastrado");
        }

        GrafoCurricular grafoAtual = obterGrafoUseCase.executar(Optional.empty());
        grafoAtual.adicionarAresta(novo.preRequisitoId(), novo.disciplinaId());
        ordenacaoTopologica.ordenar(grafoAtual);

        return preRequisitoRepository.save(novo);
    }
}
