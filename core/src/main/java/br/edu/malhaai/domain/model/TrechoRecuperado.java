package br.edu.malhaai.domain.model;

public record TrechoRecuperado(
        Long documentoId,
        String titulo,
        String trecho,
        double similaridade
) {
}
