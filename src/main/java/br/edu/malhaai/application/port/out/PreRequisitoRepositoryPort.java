package br.edu.malhaai.application.port.out;

import br.edu.malhaai.domain.model.PreRequisito;

import java.util.List;

public interface PreRequisitoRepositoryPort {

    List<PreRequisito> findAll();

    boolean existsByDisciplinaIdAndPreRequisitoId(Long disciplinaId, Long preRequisitoId);

    PreRequisito save(PreRequisito preRequisito);
}
