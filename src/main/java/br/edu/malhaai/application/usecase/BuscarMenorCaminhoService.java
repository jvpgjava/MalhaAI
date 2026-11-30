package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.BuscarMenorCaminhoUseCase;
import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.domain.exception.DisciplinaNaoEncontradaException;
import br.edu.malhaai.domain.model.AlunoProgresso;
import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.domain.service.BuscadorMenorCaminho;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class BuscarMenorCaminhoService implements BuscarMenorCaminhoUseCase {

    private final ObterGrafoUseCase obterGrafoUseCase;
    private final BuscadorMenorCaminho buscadorMenorCaminho;
    private final AlunoProgressoRepositoryPort progressoRepository;

    public BuscarMenorCaminhoService(
            ObterGrafoUseCase obterGrafoUseCase,
            BuscadorMenorCaminho buscadorMenorCaminho,
            AlunoProgressoRepositoryPort progressoRepository
    ) {
        this.obterGrafoUseCase = Objects.requireNonNull(obterGrafoUseCase);
        this.buscadorMenorCaminho = Objects.requireNonNull(buscadorMenorCaminho);
        this.progressoRepository = Objects.requireNonNull(progressoRepository);
    }

    @Override
    public List<Long> executar(
            Long destinoId,
            Optional<Long> origemId,
            UUID usuarioId,
            Optional<Semestre> semestreOferta
    ) {
        Objects.requireNonNull(destinoId, "destinoId é obrigatório");

        GrafoCurricular grafo = obterGrafoUseCase.executar(semestreOferta);
        if (!grafo.contemDisciplina(destinoId)) {
            throw new DisciplinaNaoEncontradaException(destinoId);
        }

        boolean origemExplicita = origemId != null && origemId.isPresent();
        Set<Long> concluidas = origemExplicita ? Set.of() : carregarConcluidas(usuarioId);
        Set<Long> fontes = resolverFontes(grafo, origemId, concluidas);

        List<Long> caminho = buscadorMenorCaminho.buscar(grafo, fontes, destinoId);

        if (!origemExplicita && caminho.size() > 1 && !concluidas.isEmpty()) {
            return caminho.stream()
                    .filter(id -> !concluidas.contains(id) || id.equals(destinoId))
                    .toList();
        }
        return caminho;
    }

    private Set<Long> carregarConcluidas(UUID usuarioId) {
        if (usuarioId == null) {
            return Set.of();
        }
        return progressoRepository.findByUsuarioId(usuarioId)
                .map(AlunoProgresso::disciplinasConcluidas)
                .orElse(Set.of());
    }

    private Set<Long> resolverFontes(GrafoCurricular grafo, Optional<Long> origemId, Set<Long> concluidas) {
        if (origemId != null && origemId.isPresent()) {
            Long id = origemId.get();
            if (!grafo.contemDisciplina(id)) {
                throw new DisciplinaNaoEncontradaException(id);
            }
            return Set.of(id);
        }
        if (concluidas.isEmpty()) {
            return grafo.fontesIniciais();
        }
        return concluidas;
    }
}
