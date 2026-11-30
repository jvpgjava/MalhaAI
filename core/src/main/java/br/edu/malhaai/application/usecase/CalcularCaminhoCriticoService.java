package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.CalcularCaminhoCriticoUseCase;
import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.domain.model.AlunoProgresso;
import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.domain.service.CalculadorCaminhoCritico;
import br.edu.malhaai.domain.service.CaminhoCriticoResultado;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class CalcularCaminhoCriticoService implements CalcularCaminhoCriticoUseCase {

    private final ObterGrafoUseCase obterGrafoUseCase;
    private final CalculadorCaminhoCritico calculadorCaminhoCritico;
    private final AlunoProgressoRepositoryPort progressoRepository;

    public CalcularCaminhoCriticoService(
            ObterGrafoUseCase obterGrafoUseCase,
            CalculadorCaminhoCritico calculadorCaminhoCritico,
            AlunoProgressoRepositoryPort progressoRepository
    ) {
        this.obterGrafoUseCase = Objects.requireNonNull(obterGrafoUseCase);
        this.calculadorCaminhoCritico = Objects.requireNonNull(calculadorCaminhoCritico);
        this.progressoRepository = Objects.requireNonNull(progressoRepository);
    }

    @Override
    public CaminhoCriticoResultado executar(Optional<Semestre> semestreOferta, Optional<UUID> usuarioId) {
        GrafoCurricular grafo = obterGrafoUseCase.executar(semestreOferta);
        if (usuarioId != null && usuarioId.isPresent()) {
            Set<Long> concluidas = progressoRepository.findByUsuarioId(usuarioId.get())
                    .map(AlunoProgresso::disciplinasConcluidas)
                    .orElse(Set.of());
            grafo = grafo.removerConcluidas(concluidas);
        }
        return calculadorCaminhoCritico.calcular(grafo);
    }
}
