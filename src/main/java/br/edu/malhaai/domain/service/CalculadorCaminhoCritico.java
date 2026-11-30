package br.edu.malhaai.domain.service;

import br.edu.malhaai.domain.model.GrafoCurricular;

public interface CalculadorCaminhoCritico {

    CaminhoCriticoResultado calcular(GrafoCurricular grafo);
}
