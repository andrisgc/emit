package io.emit.interfaces.mapper;

import io.emit.application.usecase.RegistrarUsuarioInput;
import io.emit.domain.entity.Usuario;
import io.emit.interfaces.dto.RegistroRequest;
import io.emit.interfaces.dto.UsuarioResponse;

/**
 * Converte DTOs HTTP (interfaces) <-> Input (application) e Domain (Usuario).
 * Garante que campos sensíveis (senhaHash, tokens) nunca vazem nas respostas REST.
 */
public final class UsuarioDtoMapper {
    private UsuarioDtoMapper() {}

    public static RegistrarUsuarioInput toInput(RegistroRequest request) {
        return new RegistrarUsuarioInput(
                request.nome(),
                request.email(),
                request.senha()
        );
    }

    public static UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail().endereco(),
                usuario.isAtivo(),
                usuario.isEmailConfirmado(),
                usuario.getDataCadastro()
        );
    }
}
