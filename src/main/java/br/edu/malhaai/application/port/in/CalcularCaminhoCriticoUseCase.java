package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.domain.service.CaminhoCriticoResultado;

import java.util.Optional;
import java.util.UUID;

public interface CalcularCaminhoCriticoUseCase {

    CaminhoCriticoResultado executar(Optional<Semestre> semestreOferta, Optional<UUID> usuarioId);
}
