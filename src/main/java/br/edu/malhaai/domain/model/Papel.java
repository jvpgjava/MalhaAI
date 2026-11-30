package br.edu.malhaai.domain.model;

public enum Papel {
    ALUNO,
    PROFESSOR,
    COORDENACAO,
    DEV;

    public boolean podeGerenciarMatriz() {
        return this == COORDENACAO || this == DEV;
    }

    public boolean podeGerenciarOferta() {
        return this == COORDENACAO || this == DEV;
    }

    public boolean podeConsultarReaDeQualquerAluno() {
        return this == COORDENACAO || this == DEV;
    }

    public boolean podeIndexarDocumentos() {
        return this == PROFESSOR || this == COORDENACAO || this == DEV;
    }

    public boolean podeGerenciarUsuarios() {
        return this == DEV;
    }
}
