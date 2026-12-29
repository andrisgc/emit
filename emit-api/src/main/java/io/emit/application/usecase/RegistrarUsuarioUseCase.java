package io.emit.application.usecase;

import io.emit.application.port.out.PasswordEncoderPort;
import io.emit.domain.entity.Usuario;
import io.emit.domain.exception.UsuarioJaCadastradoException;
import io.emit.domain.repository.UsuarioRepository;
import io.emit.domain.valueobject.Email;

public class RegistrarUsuarioUseCase {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoderPort passwordEncoder;

    public RegistrarUsuarioUseCase(UsuarioRepository usuarioRepository, PasswordEncoderPort passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario execute(RegistrarUsuarioInput input) {
        Email email = new Email(input.email());

        if (Boolean.TRUE.equals(usuarioRepository.existsByEmail(email.endereco()))) {
            throw new UsuarioJaCadastradoException(email.endereco());
        }

        String senhaHash = passwordEncoder.encode(input.senha());
        Usuario novoUsuario = Usuario.criarNovo(input.nome(), email, senhaHash);

        return usuarioRepository.save(novoUsuario);
    }
}
