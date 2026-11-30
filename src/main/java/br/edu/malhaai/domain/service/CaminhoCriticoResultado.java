package br.edu.malhaai.domain.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record CaminhoCriticoResultado(
        Map<Long, Integer> semestreMinimoPorDisciplina,
        int totalSemestres,
        List<Long> caminhoCriticoIds
) {

    public CaminhoCriticoResultado {
        semestreMinimoPorDisciplina = semestreMinimoPorDisciplina == null
                ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(semestreMinimoPorDisciplina));
        caminhoCriticoIds = caminhoCriticoIds == null ? List.of() : List.copyOf(caminhoCriticoIds);
    }
}
