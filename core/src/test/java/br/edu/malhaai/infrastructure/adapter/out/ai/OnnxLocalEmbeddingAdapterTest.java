package br.edu.malhaai.infrastructure.adapter.out.ai;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class OnnxLocalEmbeddingAdapterTest {

    @Test
    void deveCalcularMeanPoolingIgnorandoPaddingENormalizarL2() {
        float[][][] hidden = new float[][][]{
                {
                        {3.0f, 0.0f},
                        {3.0f, 8.0f},
                        {999.0f, 999.0f}
                }
        };
        long[] mask = new long[]{1L, 1L, 0L};

        float[] result = OnnxLocalEmbeddingAdapter.meanPoolAndNormalize(hidden, mask);

        assertThat(result).hasSize(2);
        assertThat(result[0]).isCloseTo(0.6f, within(1e-5f));
        assertThat(result[1]).isCloseTo(0.8f, within(1e-5f));
    }

    @Test
    void deveRetornarVetorZeroQuandoMascaraEstaZerada() {
        float[][][] hidden = new float[][][]{
                {
                        {5.0f, -2.0f}
                }
        };
        long[] mask = new long[]{0L};

        float[] result = OnnxLocalEmbeddingAdapter.meanPoolAndNormalize(hidden, mask);

        assertThat(result).containsExactly(0.0f, 0.0f);
    }
}
