package io.emit.domain.repository;

import io.emit.domain.entity.Usuario;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta de repositório do domínio (contrato puro, sem dependência de JPA/Spring).
 * Implementada na camada infrastructure por UsuarioRepositoryImpl.
 */
public interface UsuarioRepository {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    Usuario save(Usuario usuario);
    Optional<Usuario> findById(UUID id);
}
