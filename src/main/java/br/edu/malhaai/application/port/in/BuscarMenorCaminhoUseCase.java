package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.Semestre;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BuscarMenorCaminhoUseCase {

    List<Long> executar(
            Long destinoId,
            Optional<Long> origemId,
            UUID usuarioId,
            Optional<Semestre> semestreOferta
    );
}
