package br.edu.malhaai.infrastructure.adapter.out.persistence.entity;

import br.edu.malhaai.domain.model.Papel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "usuario")
public class UsuarioJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Papel papel;

    protected UsuarioJpaEntity() {
    }

    public UsuarioJpaEntity(UUID id, String email, String senhaHash, Papel papel) {
        this.id = id;
        this.email = email;
        this.senhaHash = senhaHash;
        this.papel = papel;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public Papel getPapel() {
        return papel;
    }
}
