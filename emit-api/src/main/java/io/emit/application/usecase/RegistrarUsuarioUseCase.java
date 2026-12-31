package io.emit.application.usecase;

import io.emit.application.port.out.PasswordEncoderPort;
import io.emit.domain.entity.Usuario;
import io.emit.domain.exception.UsuarioJaCadastradoException;
import io.emit.domain.repository.UsuarioRepository;
import io.emit.domain.valueobject.Email;

/**
 * Caso de uso de cadastro de usuário (RF01).
 * Não utiliza @Service propositalmente para manter application livre de Spring — instanciado via BeanConfig.
 */
public class RegistrarUsuarioUseCase {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoderPort passwordEncoder;

    public RegistrarUsuarioUseCase(UsuarioRepository usuarioRepository, PasswordEncoderPort passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario execute(RegistrarUsuarioInput input) {
        Email email = new Email(input.email());

        if (usuarioRepository.existsByEmail(email.endereco())) {
            throw new UsuarioJaCadastradoException(email.endereco());
        }

        String senhaHash = passwordEncoder.encode(input.senha());
        Usuario novoUsuario = Usuario.criarNovo(input.nome(), email, senhaHash);

        return usuarioRepository.save(novoUsuario);
    }
}
