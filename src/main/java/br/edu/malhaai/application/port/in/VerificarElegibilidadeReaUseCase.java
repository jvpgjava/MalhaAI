package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.ElegibilidadeRea;
import br.edu.malhaai.domain.model.Semestre;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VerificarElegibilidadeReaUseCase {

    List<ElegibilidadeRea> executar(UUID usuarioId, Optional<Semestre> semestre);
}
