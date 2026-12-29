package io.emit.application.usecase;

public record RegistrarUsuarioInput(
        String nome,
        String email,
        String senha
) {}
