package br.edu.malhaai.application.port.out;

public interface LlmPort {

    String gerarTexto(String systemPrompt, String userPrompt);
}
