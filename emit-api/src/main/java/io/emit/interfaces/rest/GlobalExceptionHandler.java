package io.emit.interfaces.rest;

import io.emit.domain.exception.UsuarioJaCadastradoException;
import io.emit.domain.exception.ValidacaoDominioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Intercepta exceções lançadas pelos controllers e traduz para respostas HTTP padronizadas (RFC 7807 - ProblemDetail).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(UsuarioJaCadastradoException.class)
    public ProblemDetail handleUsuarioJaCadastrado(UsuarioJaCadastradoException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                e.getMessage()
        );
        problem.setTitle("Conflito de dados");
        problem.setType(URI.create("https://emit.io/errors/conflito"));
        problem.setProperty("timestamp", Instant.now());

        return problem;
    }

    // Protege contra race conditions (ex.: 2 cadastros simultâneos com mesmo e-mail) sem expor detalhes SQL ao cliente.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException e) {
        log.warn("Violação de integridade de dados: {}", e.getMostSpecificCause().getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Já existe um registro conflitante com os dados informados."
        );
        problem.setTitle("Conflito de integridade");
        problem.setType(URI.create("https://emit.io/errors/conflito-integridade"));
        problem.setProperty("timestamp", Instant.now());

        return problem;
    }

    @ExceptionHandler(ValidacaoDominioException.class)
    public ProblemDetail handleValidacaoDominio(ValidacaoDominioException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                e.getMessage()
        );
        problem.setTitle("Erro de domínio");
        problem.setType(URI.create("https://emit.io/errors/validacao-dominio"));
        problem.setProperty("timestamp", Instant.now());

        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Campos inválidos na requisição."
        );
        problem.setTitle("Erro de validação");
        problem.setType(URI.create("https://emit.io/errors/validacao"));
        problem.setProperty("timestamp", Instant.now());

        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

        problem.setProperty("errors", errors);
        return problem;
    }

    // Fallback de segurança: registra stack trace completo no log interno e retorna mensagem genérica ao cliente.
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(Exception e) {
        log.error("Erro interno inesperado", e);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro interno inesperado. Tente novamente mais tarde."
        );
        problem.setTitle("Erro interno do servidor");
        problem.setType(URI.create("https://emit.io/errors/erro-interno"));
        problem.setProperty("timestamp", Instant.now());

        return problem;
    }
}
