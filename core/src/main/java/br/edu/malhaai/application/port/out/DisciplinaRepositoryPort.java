package br.edu.malhaai.application.port.out;

import br.edu.malhaai.domain.model.Disciplina;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface DisciplinaRepositoryPort {

    List<Disciplina> findAll();

    Optional<Disciplina> findById(Long id);

    boolean existsById(Long id);

    Set<Long> findAllIds();

    Disciplina save(Disciplina disciplina);
}
