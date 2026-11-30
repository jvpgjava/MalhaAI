package br.edu.malhaai.domain.model;

import br.edu.malhaai.domain.exception.SemestreInvalidoException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record Semestre(String valor) implements Comparable<Semestre> {

    private static final Pattern PADRAO = Pattern.compile("^\\s*(\\d{4})\\s*[./\\-]?\\s*([12])\\s*$");

    public Semestre {
        if (valor == null || valor.isBlank()) {
            throw new SemestreInvalidoException(String.valueOf(valor));
        }
        Matcher matcher = PADRAO.matcher(valor.trim());
        if (!matcher.matches()) {
            throw new SemestreInvalidoException(valor);
        }
        valor = matcher.group(1) + "." + matcher.group(2);
    }

    public static Semestre de(String bruto) {
        return new Semestre(bruto);
    }

    public static Optional<Semestre> deOpcional(String bruto) {
        if (bruto == null || bruto.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(new Semestre(bruto));
    }

    public Set<String> variantes() {
        String[] partes = valor.split("\\.");
        Set<String> out = new LinkedHashSet<>();
        out.add(valor);
        out.add(partes[0] + "/" + partes[1]);
        out.add(partes[0] + "-" + partes[1]);
        return Set.copyOf(out);
    }

    public static List<String> presets() {
        return List.of("2025.1", "2025.2", "2026.1", "2026.2");
    }

    @Override
    public int compareTo(Semestre other) {
        return this.valor.compareTo(other.valor);
    }

    @Override
    public String toString() {
        return valor;
    }
}
