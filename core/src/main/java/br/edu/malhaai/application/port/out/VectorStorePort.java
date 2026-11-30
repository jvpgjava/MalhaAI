package br.edu.malhaai.application.port.out;

import br.edu.malhaai.domain.model.FonteTipo;
import br.edu.malhaai.domain.model.TrechoRecuperado;

import java.util.List;

public interface VectorStorePort {

    record ChunkPendente(long id, Long documentoId, String titulo, String trecho) {
    }

    void indexar(Long documentoId, String titulo, String chunk, float[] embedding, FonteTipo fonteTipo);

    List<TrechoRecuperado> buscarSimilares(float[] embedding, int k);

    List<ChunkPendente> listarSemEmbedding();

    void atualizarEmbedding(long chunkId, float[] embedding);
}
