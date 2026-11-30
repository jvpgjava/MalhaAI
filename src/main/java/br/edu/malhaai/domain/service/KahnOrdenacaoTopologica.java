package br.edu.malhaai.domain.service;

import br.edu.malhaai.domain.exception.GrafoCiclicoException;
import br.edu.malhaai.domain.model.GrafoCurricular;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

public final class KahnOrdenacaoTopologica implements OrdenacaoTopologica {

    @Override
    public List<Long> ordenar(GrafoCurricular grafo) {
        Objects.requireNonNull(grafo, "grafo é obrigatório");

        Map<Long, Integer> grauEntrada = new HashMap<>();
        for (Long id : grafo.getNos().keySet()) {
            grauEntrada.put(id, 0);
        }
        for (Map.Entry<Long, Set<Long>> entry : grafo.getAdjacencia().entrySet()) {
            for (Long destino : entry.getValue()) {
                grauEntrada.merge(destino, 1, Integer::sum);
            }
        }

        PriorityQueue<Long> fila = new PriorityQueue<>();
        for (Map.Entry<Long, Integer> entry : grauEntrada.entrySet()) {
            if (entry.getValue() == 0) {
                fila.add(entry.getKey());
            }
        }

        List<Long> ordenados = new ArrayList<>(grafo.getNos().size());
        while (!fila.isEmpty()) {
            Long atual = fila.poll();
            ordenados.add(atual);
            for (Long vizinho : grafo.dependentesDe(atual)) {
                int novoGrau = grauEntrada.merge(vizinho, -1, Integer::sum);
                if (novoGrau == 0) {
                    fila.add(vizinho);
                }
            }
        }

        if (ordenados.size() != grafo.getNos().size()) {
            throw new GrafoCiclicoException(
                    "Ciclo detectado no grafo curricular: ordenação topológica incompleta"
            );
        }
        return List.copyOf(ordenados);
    }
}
