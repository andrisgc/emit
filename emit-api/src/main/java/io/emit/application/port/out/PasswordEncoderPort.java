package io.emit.application.port.out;

/**
 * Outbound Port para hash e verificação de senhas.
 * Mantém a camada application desacoplada do Spring Security (implementada em infrastructure).
 */
public interface PasswordEncoderPort {
    String encode(CharSequence rawPassword);
    boolean matches(CharSequence rawPassword, String encodedPassword);
}
