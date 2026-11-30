package br.edu.malhaai.domain.model;

public record Disciplina(
        Long id,
        String nome,
        int semestreSugerido,
        int cargaHoraria
) {

    public Disciplina {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da disciplina é obrigatório");
        }
        nome = nome.trim();
        if (nome.length() < 2 || nome.length() > 200) {
            throw new IllegalArgumentException("Nome da disciplina deve ter entre 2 e 200 caracteres");
        }
        if (semestreSugerido < 1 || semestreSugerido > 20) {
            throw new IllegalArgumentException("Semestre sugerido deve estar entre 1 e 20");
        }
        if (cargaHoraria < 1 || cargaHoraria > 1000) {
            throw new IllegalArgumentException("Carga horária deve estar entre 1 e 1000 horas");
        }
    }

    public static Disciplina nova(String nome, int semestreSugerido, int cargaHoraria) {
        return new Disciplina(null, nome, semestreSugerido, cargaHoraria);
    }
}
