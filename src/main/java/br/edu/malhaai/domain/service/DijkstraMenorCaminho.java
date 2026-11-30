package br.edu.malhaai.domain.service;

import br.edu.malhaai.domain.model.GrafoCurricular;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

public final class DijkstraMenorCaminho implements BuscadorMenorCaminho {

    private record NoDistancia(Long id, int distancia) {
    }

    @Override
    public List<Long> buscar(GrafoCurricular grafo, Set<Long> origens, Long destino) {
        Objects.requireNonNull(grafo, "grafo é obrigatório");
        Objects.requireNonNull(destino, "destino é obrigatório");

        if (origens == null || origens.isEmpty() || !grafo.contemDisciplina(destino)) {
            return List.of();
        }
        if (origens.contains(destino)) {
            return List.of(destino);
        }

        Map<Long, Integer> distancias = new HashMap<>();
        Map<Long, Long> predecessores = new HashMap<>();
        PriorityQueue<NoDistancia> fila = new PriorityQueue<>(
                Comparator.comparingInt(NoDistancia::distancia).thenComparingLong(NoDistancia::id)
        );

        for (Long origem : origens) {
            if (grafo.contemDisciplina(origem)) {
                distancias.put(origem, 0);
                fila.add(new NoDistancia(origem, 0));
            }
        }
        if (distancias.isEmpty()) {
            return List.of();
        }

        Set<Long> visitados = new HashSet<>();
        while (!fila.isEmpty()) {
            NoDistancia atual = fila.poll();
            if (!visitados.add(atual.id())) {
                continue;
            }
            if (atual.id().equals(destino)) {
                break;
            }
            int distAtual = distancias.getOrDefault(atual.id(), Integer.MAX_VALUE);
            for (Long vizinho : grafo.dependentesDe(atual.id())) {
                int novaDist = distAtual + 1;
                int distAtualVizinho = distancias.getOrDefault(vizinho, Integer.MAX_VALUE);
                if (novaDist < distAtualVizinho
                        || (novaDist == distAtualVizinho && atual.id() < predecessores.getOrDefault(vizinho, Long.MAX_VALUE))) {
                    distancias.put(vizinho, novaDist);
                    predecessores.put(vizinho, atual.id());
                    fila.add(new NoDistancia(vizinho, novaDist));
                }
            }
        }

        if (!distancias.containsKey(destino)) {
            return List.of();
        }

        List<Long> caminho = new ArrayList<>();
        Long cursor = destino;
        while (cursor != null) {
            caminho.add(cursor);
            if (origens.contains(cursor)) {
                break;
            }
            cursor = predecessores.get(cursor);
        }
        Collections.reverse(caminho);
        return List.copyOf(caminho);
    }
}
