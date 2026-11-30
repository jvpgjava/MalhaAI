package br.edu.malhaai.domain.model;

public record DocumentoInstitucional(
        Long id,
        String titulo,
        String conteudo
) {

    public DocumentoInstitucional {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Título do documento é obrigatório");
        }
        if (conteudo == null || conteudo.isBlank()) {
            throw new IllegalArgumentException("Conteúdo do documento é obrigatório");
        }
    }
}
