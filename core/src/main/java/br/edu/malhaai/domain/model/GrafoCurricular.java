package br.edu.malhaai.domain.model;

import br.edu.malhaai.domain.exception.PreRequisitoInvalidoException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class GrafoCurricular {

    private final Map<Long, Disciplina> nos = new LinkedHashMap<>();
    private final Map<Long, Set<Long>> adjacencia = new LinkedHashMap<>();
    private final Map<Long, Set<Long>> preRequisitos = new LinkedHashMap<>();

    public Map<Long, Disciplina> getNos() {
        return Collections.unmodifiableMap(nos);
    }

    public Map<Long, Set<Long>> getAdjacencia() {
        return unmodifiableNestedMap(adjacencia);
    }

    public Map<Long, Set<Long>> getPreRequisitos() {
        return unmodifiableNestedMap(preRequisitos);
    }

    public boolean contemDisciplina(Long disciplinaId) {
        return disciplinaId != null && nos.containsKey(disciplinaId);
    }

    public Optional<Disciplina> buscarDisciplina(Long disciplinaId) {
        return Optional.ofNullable(nos.get(disciplinaId));
    }

    public Set<Long> preRequisitosDe(Long disciplinaId) {
        Set<Long> pre = preRequisitos.get(disciplinaId);
        return pre == null ? Set.of() : Collections.unmodifiableSet(pre);
    }

    public Set<Long> dependentesDe(Long disciplinaId) {
        Set<Long> dep = adjacencia.get(disciplinaId);
        return dep == null ? Set.of() : Collections.unmodifiableSet(dep);
    }

    public boolean preRequisitosCumpridos(Long disciplinaId, Set<Long> concluidas) {
        Set<Long> feitas = concluidas == null ? Set.of() : concluidas;
        return preRequisitosDe(disciplinaId).stream().allMatch(feitas::contains);
    }

    public Set<Long> fontesIniciais() {
        return nos.keySet().stream()
                .filter(id -> preRequisitosDe(id).isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public void adicionarDisciplina(Disciplina disciplina) {
        Objects.requireNonNull(disciplina, "disciplina é obrigatória");
        Objects.requireNonNull(disciplina.id(), "disciplina.id é obrigatório no grafo");
        nos.put(disciplina.id(), disciplina);
        adjacencia.computeIfAbsent(disciplina.id(), _ -> new LinkedHashSet<>());
        preRequisitos.computeIfAbsent(disciplina.id(), _ -> new LinkedHashSet<>());
    }

    public void adicionarAresta(Long preRequisitoId, Long disciplinaId) {
        Objects.requireNonNull(preRequisitoId, "preRequisitoId é obrigatório");
        Objects.requireNonNull(disciplinaId, "disciplinaId é obrigatório");
        if (preRequisitoId.equals(disciplinaId)) {
            throw new PreRequisitoInvalidoException("Uma disciplina não pode ser pré-requisito de si mesma");
        }
        if (!nos.containsKey(preRequisitoId) || !nos.containsKey(disciplinaId)) {
            throw new PreRequisitoInvalidoException(
                    "Ambos os nós devem existir no grafo antes de adicionar a aresta"
            );
        }
        adjacencia.computeIfAbsent(preRequisitoId, _ -> new LinkedHashSet<>()).add(disciplinaId);
        preRequisitos.computeIfAbsent(disciplinaId, _ -> new LinkedHashSet<>()).add(preRequisitoId);
    }

    public GrafoCurricular filtrarPorOfertadas(Set<Long> idsOfertados) {
        Set<Long> ofertados = idsOfertados == null ? Set.of() : idsOfertados;
        GrafoCurricular filtrado = new GrafoCurricular();
        for (Disciplina disciplina : nos.values()) {
            if (ofertados.contains(disciplina.id())) {
                filtrado.adicionarDisciplina(disciplina);
            }
        }
        copiarArestasPreservadas(filtrado);
        return filtrado;
    }

    public GrafoCurricular removerConcluidas(Set<Long> concluidas) {
        if (concluidas == null || concluidas.isEmpty()) {
            return this;
        }
        GrafoCurricular restante = new GrafoCurricular();
        for (Disciplina disciplina : nos.values()) {
            if (!concluidas.contains(disciplina.id())) {
                restante.adicionarDisciplina(disciplina);
            }
        }
        copiarArestasPreservadas(restante);
        return restante;
    }

    private void copiarArestasPreservadas(GrafoCurricular destino) {
        for (Map.Entry<Long, Set<Long>> entry : adjacencia.entrySet()) {
            Long preReqId = entry.getKey();
            if (!destino.nos.containsKey(preReqId)) {
                continue;
            }
            for (Long disciplinaId : entry.getValue()) {
                if (destino.nos.containsKey(disciplinaId)) {
                    destino.adicionarAresta(preReqId, disciplinaId);
                }
            }
        }
    }

    private static Map<Long, Set<Long>> unmodifiableNestedMap(Map<Long, Set<Long>> source) {
        Map<Long, Set<Long>> copy = new LinkedHashMap<>(source.size());
        source.forEach((k, v) -> copy.put(k, Collections.unmodifiableSet(v)));
        return Collections.unmodifiableMap(copy);
    }
}
