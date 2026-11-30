package br.edu.malhaai.domain.service;

import br.edu.malhaai.domain.model.GrafoCurricular;

import java.util.List;
import java.util.Set;

public interface BuscadorMenorCaminho {

    List<Long> buscar(GrafoCurricular grafo, Set<Long> origens, Long destino);
}
