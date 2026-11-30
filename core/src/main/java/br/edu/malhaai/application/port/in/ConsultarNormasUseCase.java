package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.TrechoRecuperado;

import java.util.List;

public interface ConsultarNormasUseCase {

    record RespostaNormas(String resposta, List<TrechoRecuperado> fontes) {
        public RespostaNormas {
            fontes = fontes == null ? List.of() : List.copyOf(fontes);
        }
    }

    RespostaNormas executar(String pergunta);
}
