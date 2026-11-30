package br.edu.malhaai.application.port.out;

import br.edu.malhaai.domain.model.ConflitoHorario;
import br.edu.malhaai.domain.model.Semestre;

import java.util.List;

public interface ConflitoHorarioRepositoryPort {

    List<ConflitoHorario> findAll();

    List<ConflitoHorario> findBySemestre(Semestre semestre);
}
