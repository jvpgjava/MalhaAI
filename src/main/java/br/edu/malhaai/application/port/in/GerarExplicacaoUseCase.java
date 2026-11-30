package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.Semestre;

import java.util.Optional;
import java.util.UUID;

public interface GerarExplicacaoUseCase {

    String executar(Long disciplinaId, Optional<Semestre> semestreOferta, Optional<UUID> usuarioId);
}
