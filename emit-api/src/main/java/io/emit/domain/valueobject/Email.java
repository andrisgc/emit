package io.emit.domain.valueobject;

import io.emit.domain.exception.ValidacaoDominioException;
import java.util.regex.Pattern;

// Construtor compacto do record: valida formato e normaliza (trim + minúsculas) antes da atribuição imutável.
public record Email(String endereco) {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    public Email {
        if (!isValido(endereco)) {
            throw new ValidacaoDominioException("Formato de e-mail inválido: " + endereco);
        }
        endereco = endereco.trim().toLowerCase();
    }

    public static boolean isValido(String email) {
        return email != null && !email.isBlank() && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    @Override
    public String toString() {
        return endereco;
    }
}
