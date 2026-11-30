package br.edu.malhaai.domain.model;

import java.util.Locale;
import java.util.regex.Pattern;

public record Email(String valor) {

    private static final Pattern PADRAO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public Email {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("E-mail é obrigatório");
        }
        String normalizado = valor.trim().toLowerCase(Locale.ROOT);
        if (normalizado.length() > 254 || !PADRAO.matcher(normalizado).matches()) {
            throw new IllegalArgumentException("E-mail inválido");
        }
        valor = normalizado;
    }

    public static Email de(String bruto) {
        return new Email(bruto);
    }

    @Override
    public String toString() {
        return valor;
    }
}
