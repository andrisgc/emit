package io.emit.application.usecase;

/**
 * DTO de entrada do caso de uso de registro.
 * Desacopla a camada application dos DTOs HTTP/JSON da camada interfaces.
 */
public record RegistrarUsuarioInput(
        String nome,
        String email,
        String senha
) {}
