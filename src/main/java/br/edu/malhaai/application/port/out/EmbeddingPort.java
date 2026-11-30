package br.edu.malhaai.application.port.out;

public interface EmbeddingPort {

    float[] embedQuery(String texto);

    float[] embedPassage(String texto);
}
