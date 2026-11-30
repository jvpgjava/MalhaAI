package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.VerificarElegibilidadeReaUseCase;
import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.application.port.out.ConflitoHorarioRepositoryPort;
import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.application.port.out.OfertaSemestralRepositoryPort;
import br.edu.malhaai.domain.model.AlunoProgresso;
import br.edu.malhaai.domain.model.ConflitoHorario;
import br.edu.malhaai.domain.model.ElegibilidadeRea;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.domain.policy.RegraElegibilidadeRea;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class VerificarElegibilidadeReaService implements VerificarElegibilidadeReaUseCase {

    private final DisciplinaRepositoryPort disciplinaRepository;
    private final AlunoProgressoRepositoryPort progressoRepository;
    private final OfertaSemestralRepositoryPort ofertaRepository;
    private final ConflitoHorarioRepositoryPort conflitoRepository;
    private final RegraElegibilidadeRea regraElegibilidadeRea;

    public VerificarElegibilidadeReaService(
            DisciplinaRepositoryPort disciplinaRepository,
            AlunoProgressoRepositoryPort progressoRepository,
            OfertaSemestralRepositoryPort ofertaRepository,
            ConflitoHorarioRepositoryPort conflitoRepository,
            RegraElegibilidadeRea regraElegibilidadeRea
    ) {
        this.disciplinaRepository = Objects.requireNonNull(disciplinaRepository);
        this.progressoRepository = Objects.requireNonNull(progressoRepository);
        this.ofertaRepository = Objects.requireNonNull(ofertaRepository);
        this.conflitoRepository = Objects.requireNonNull(conflitoRepository);
        this.regraElegibilidadeRea = Objects.requireNonNull(regraElegibilidadeRea);
    }

    @Override
    public List<ElegibilidadeRea> executar(UUID usuarioId, Optional<Semestre> semestre) {
        Objects.requireNonNull(usuarioId, "usuarioId é obrigatório");
        Optional<Semestre> filtro = semestre == null ? Optional.empty() : semestre;

        Set<Long> todasIds = disciplinaRepository.findAllIds();
        Set<Long> concluidas = progressoRepository.findByUsuarioId(usuarioId)
                .map(AlunoProgresso::disciplinasConcluidas)
                .orElse(Set.of());
        Set<Long> ofertadas = ofertaRepository.findDisciplinaIdsOfertadas(filtro);
        List<ConflitoHorario> conflitos = filtro
                .map(conflitoRepository::findBySemestre)
                .orElseGet(conflitoRepository::findAll);

        return regraElegibilidadeRea.avaliar(todasIds, concluidas, ofertadas, conflitos);
    }
}
