package br.edu.malhaai.domain.util;

public final class TextoSeguro {

    private static final int DEFAULT_MAX = 2000;

    private TextoSeguro() {
    }

    public static String sanitizarParaLlm(String bruto) {
        return sanitizarParaLlm(bruto, DEFAULT_MAX);
    }

    public static String sanitizarParaLlm(String bruto, int maxLen) {
        if (bruto == null) {
            return "";
        }
        String sanitized = bruto
                .replace('\u0000', ' ')
                .replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", " ")
                .replaceAll("[\\r\\n\\t]+", " ")
                .replaceAll("\\s{2,}", " ")
                .trim();
        if (sanitized.length() > maxLen) {
            return sanitized.substring(0, maxLen);
        }
        return sanitized;
    }

    public static String enveloparComoDado(String texto) {
        return "<<USER_DATA>>\n" + sanitizarParaLlm(texto) + "\n<</USER_DATA>>";
    }

    public static String limparFormatacaoTexto(String bruto) {
        if (bruto == null || bruto.isBlank()) {
            return "";
        }
        return bruto
                .replaceAll("[*`$#_~]+", "")
                .replaceAll("(?m)^\\s*[-•+]\\s+", "")
                .replaceAll("\\s*[—–]\\s*", ", ")
                .replaceAll("\\s+--\\s+", ", ")
                .replaceAll("(?m)[ \\t]{2,}", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
