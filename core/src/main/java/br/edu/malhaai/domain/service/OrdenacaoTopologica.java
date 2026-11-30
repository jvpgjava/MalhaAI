package br.edu.malhaai.domain.service;

import br.edu.malhaai.domain.model.GrafoCurricular;

import java.util.List;

public interface OrdenacaoTopologica {

    List<Long> ordenar(GrafoCurricular grafo);
}
