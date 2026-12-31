package io.emit.infrastructure.config;

import io.emit.application.port.out.PasswordEncoderPort;
import io.emit.application.usecase.RegistrarUsuarioUseCase;
import io.emit.domain.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Conecta os casos de uso aos adapters gerenciados pelo Spring via Injeção de Dependência.
 */
@Configuration
public class BeanConfig {

    @Bean
    public RegistrarUsuarioUseCase registrarUsuarioUseCase(
            UsuarioRepository usuarioRepository,
            PasswordEncoderPort passwordEncoder
    ) {
        return new RegistrarUsuarioUseCase(usuarioRepository, passwordEncoder);
    }
}
