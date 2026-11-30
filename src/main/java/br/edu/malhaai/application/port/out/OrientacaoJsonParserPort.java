package br.edu.malhaai.application.port.out;

import br.edu.malhaai.domain.model.OrientacaoEstruturada;

public interface OrientacaoJsonParserPort {

    OrientacaoEstruturada extrair(String bruto, String fallbackResumo);
}
