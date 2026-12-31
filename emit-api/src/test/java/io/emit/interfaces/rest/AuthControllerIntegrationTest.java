package io.emit.interfaces.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.emit.AbstractIntegrationTest;
import io.emit.infrastructure.persistence.entity.UsuarioJpaEntity;
import io.emit.infrastructure.persistence.repository.SpringDataUsuarioRepository;
import io.emit.interfaces.dto.RegistroRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class AuthControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SpringDataUsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Garante isolamento entre os testes limpando a tabela antes de cada execução.
    @BeforeEach
    void limparBanco() {
        usuarioRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /api/v1/auth/registrar deve criar usuário, retornar 201 com Location e persistir senha com BCrypt.")
    void deveRegistrarUsuarioEPersistir() throws Exception {
        var request = new RegistroRequest("Fulano da Silva", "fulanosilva@emit.io", "Senha_FoRtE-2o26%?");

        mockMvc.perform(post("/api/v1/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/usuarios/")))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nome").value("Fulano da Silva"))
                .andExpect(jsonPath("$.email").value("fulanosilva@emit.io"))
                .andExpect(jsonPath("$.ativo").value(false))
                .andExpect(jsonPath("$.emailConfirmado").value(false))
                .andExpect(jsonPath("$.dataCadastro").isNotEmpty());

        Optional<UsuarioJpaEntity> salvoOpt = usuarioRepository.findByEmail("fulanosilva@emit.io");
        assertTrue(salvoOpt.isPresent());

        UsuarioJpaEntity salvo = salvoOpt.get();
        assertEquals("Fulano da Silva", salvo.getNome());
        assertNotEquals("Senha_FoRtE-2o26%?", salvo.getSenhaHash());
        assertTrue(passwordEncoder.matches("Senha_FoRtE-2o26%?", salvo.getSenhaHash()));
        assertNotNull(salvo.getTokenConfirmacao());
    }

    @Test
    @DisplayName("Post /api/v1/auth/registrar deve retornar 409 Conflict se cadastrar e-mail duplicado.")
    void deveRetornar409QuandoEmailJaExiste() throws Exception {
        var primeiro = new RegistroRequest("Maria Silva", "maria@emit.io", "Senha_FoRtE-2o26%?");
        var segundo = new RegistroRequest("Maria Dolores", "MARIA@EMIT.IO", "Senha_FoRtE-2o26?%");

        mockMvc.perform(post("/api/v1/auth/registrar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(primeiro)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(segundo)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito de dados"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/registrar deve retornar 400 Bad Request para dados inválidos.")
    void deveRetornar400QuandoInvalido() throws Exception {
        var invalido = new RegistroRequest("A", "email-invalido", "fraca");

        mockMvc.perform(post("/api/v1/auth/registrar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de validação"))
                .andExpect(jsonPath("$.errors.nome").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.senha").exists());
    }
}
