package br.edu.malhaai.infrastructure.adapter.out.persistence;

import br.edu.malhaai.application.port.out.UsuarioRepositoryPort;
import br.edu.malhaai.domain.model.Email;
import br.edu.malhaai.domain.model.Usuario;
import br.edu.malhaai.infrastructure.adapter.out.persistence.mapper.PersistenceMapper;
import br.edu.malhaai.infrastructure.adapter.out.persistence.repository.UsuarioJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository jpaRepository;

    public UsuarioRepositoryAdapter(UsuarioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Usuario> findById(UUID id) {
        return jpaRepository.findById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    public Optional<Usuario> findByEmail(Email email) {
        return jpaRepository.findByEmail(email.valor()).map(PersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.valor());
    }

    @Override
    public List<Usuario> findAll() {
        return jpaRepository.findAll().stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Usuario save(Usuario usuario) {
        return PersistenceMapper.toDomain(jpaRepository.save(PersistenceMapper.toEntity(usuario)));
    }
}
