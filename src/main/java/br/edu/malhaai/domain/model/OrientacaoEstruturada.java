package br.edu.malhaai.domain.model;

import java.util.List;

public record OrientacaoEstruturada(
        String resumo,
        List<String> ordemSugerida,
        List<DisciplinaOrientacao> disciplinas,
        List<String> proximosPassos,
        List<String> alertas,
        boolean estruturado
) {

    public OrientacaoEstruturada {
        ordemSugerida = ordemSugerida == null ? List.of() : List.copyOf(ordemSugerida);
        disciplinas = disciplinas == null ? List.of() : List.copyOf(disciplinas);
        proximosPassos = proximosPassos == null ? List.of() : List.copyOf(proximosPassos);
        alertas = alertas == null ? List.of() : List.copyOf(alertas);
    }
}
