package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.IndexarDocumentosUseCase;
import br.edu.malhaai.application.port.out.EmbeddingPort;
import br.edu.malhaai.application.port.out.VectorStorePort;
import br.edu.malhaai.application.port.out.VectorStorePort.ChunkPendente;

import java.util.List;
import java.util.Objects;

public final class IndexarDocumentosService implements IndexarDocumentosUseCase {

    private final VectorStorePort vectorStorePort;
    private final EmbeddingPort embeddingPort;

    public IndexarDocumentosService(VectorStorePort vectorStorePort, EmbeddingPort embeddingPort) {
        this.vectorStorePort = Objects.requireNonNull(vectorStorePort);
        this.embeddingPort = Objects.requireNonNull(embeddingPort);
    }

    @Override
    public int executar() {
        List<ChunkPendente> pendentes = vectorStorePort.listarSemEmbedding();
        for (ChunkPendente chunk : pendentes) {
            float[] embedding = embeddingPort.embedPassage(chunk.trecho());
            vectorStorePort.atualizarEmbedding(chunk.id(), embedding);
        }
        return pendentes.size();
    }
}
