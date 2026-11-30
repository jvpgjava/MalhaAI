package br.edu.malhaai.application.port.out;

import br.edu.malhaai.domain.model.Usuario;

public interface TokenProviderPort {

    String gerarToken(Usuario usuario);
}
