package br.edu.malhaai.application.port.out;

import br.edu.malhaai.domain.model.Email;
import br.edu.malhaai.domain.model.Usuario;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepositoryPort {

    Optional<Usuario> findById(UUID id);

    Optional<Usuario> findByEmail(Email email);

    boolean existsByEmail(Email email);

    List<Usuario> findAll();

    Usuario save(Usuario usuario);
}
