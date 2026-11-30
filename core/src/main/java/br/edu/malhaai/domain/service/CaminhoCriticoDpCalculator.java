package br.edu.malhaai.domain.service;

import br.edu.malhaai.domain.model.GrafoCurricular;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class CaminhoCriticoDpCalculator implements CalculadorCaminhoCritico {

    private final OrdenacaoTopologica ordenacaoTopologica;

    public CaminhoCriticoDpCalculator(OrdenacaoTopologica ordenacaoTopologica) {
        this.ordenacaoTopologica = Objects.requireNonNull(ordenacaoTopologica, "ordenacaoTopologica é obrigatória");
    }

    @Override
    public CaminhoCriticoResultado calcular(GrafoCurricular grafo) {
        Objects.requireNonNull(grafo, "grafo é obrigatório");

        List<Long> ordem = ordenacaoTopologica.ordenar(grafo);
        if (ordem.isEmpty()) {
            return new CaminhoCriticoResultado(Map.of(), 0, List.of());
        }

        Map<Long, Integer> semestreMin = new LinkedHashMap<>();
        Map<Long, Long> predecessorCritico = new HashMap<>();

        for (Long id : ordem) {
            Set<Long> preReqs = grafo.preRequisitosDe(id);
            if (preReqs.isEmpty()) {
                semestreMin.put(id, 1);
                continue;
            }
            int maxPre = 0;
            Long melhorPre = null;
            for (Long pre : preReqs) {
                int valor = semestreMin.getOrDefault(pre, 1);
                if (valor > maxPre || (valor == maxPre && (melhorPre == null || pre < melhorPre))) {
                    maxPre = valor;
                    melhorPre = pre;
                }
            }
            semestreMin.put(id, maxPre + 1);
            predecessorCritico.put(id, melhorPre);
        }

        int totalSemestres = 0;
        Long fimCritico = null;
        for (Map.Entry<Long, Integer> entry : semestreMin.entrySet()) {
            int sem = entry.getValue();
            if (sem > totalSemestres || (sem == totalSemestres && (fimCritico == null || entry.getKey() < fimCritico))) {
                totalSemestres = sem;
                fimCritico = entry.getKey();
            }
        }

        List<Long> caminhoCritico = new ArrayList<>();
        Long atual = fimCritico;
        while (atual != null) {
            caminhoCritico.add(atual);
            atual = predecessorCritico.get(atual);
        }
        Collections.reverse(caminhoCritico);

        return new CaminhoCriticoResultado(semestreMin, totalSemestres, caminhoCritico);
    }
}
