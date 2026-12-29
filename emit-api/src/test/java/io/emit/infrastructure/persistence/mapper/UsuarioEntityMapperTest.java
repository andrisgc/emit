package io.emit.infrastructure.persistence.mapper;

import io.emit.domain.entity.Usuario;
import io.emit.domain.valueobject.Email;
import io.emit.infrastructure.persistence.entity.UsuarioJpaEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioEntityMapperTest {
    @Test
    @DisplayName("Deve mapear todos os campos de Usuario para UsuarioJpaEntity.")
    void deveMapearDominioParaJpaEntity() {
        UUID id = UUID.randomUUID();
        LocalDateTime dataCadastro = LocalDateTime.of(2026, 12, 1, 10, 0);
        LocalDateTime tokenExpira = LocalDateTime.of(2026, 12, 2, 10, 30);
        LocalDateTime bloqueadoAte = LocalDateTime.of(2026,12, 2, 11, 15);
        LocalDateTime atualizadoEm = LocalDateTime.of(2026, 12, 2, 11, 0);

        Usuario usuario = new Usuario(
                id,
                "Fulano da Silva",
                new Email("fulano@emit.io"),
                "hash_fulano",
                dataCadastro,
                true,
                true,
                "123",
                "456",
                tokenExpira,
                5,
                bloqueadoAte,
                atualizadoEm
        );

        UsuarioJpaEntity entity = UsuarioEntityMapper.toJpaEntity(usuario);

        assertEquals(id, entity.getId());
        assertEquals("Fulano da Silva", entity.getNome());
        assertEquals("fulano@emit.io", entity.getEmail());
        assertEquals("hash_fulano", entity.getSenhaHash());
        assertEquals(dataCadastro, entity.getDataCadastro());
        assertTrue(entity.isAtivo());
        assertTrue(entity.isEmailConfirmado());
        assertEquals("123", entity.getTokenConfirmacao());
        assertEquals("456", entity.getTokenRecuperacao());
        assertEquals(tokenExpira, entity.getTokenRecuperacaoExpira());
        assertEquals(5, entity.getTentativasLogin());
        assertEquals(bloqueadoAte, entity.getBloqueadoAte());
        assertEquals(atualizadoEm, entity.getAtualizadoEm());
    }

    @Test
    @DisplayName("Deve mapear todos os campos de UsuarioJpaEntity para Usuario.")
    void deveMapearJpaEntityParaDominio() {
        UUID id = UUID.randomUUID();
        LocalDateTime dataCadastro = LocalDateTime.of(2026, 12, 1, 10, 0);
        LocalDateTime tokenExpira = LocalDateTime.of(2026, 12, 2, 10, 30);
        LocalDateTime bloqueadoAte = LocalDateTime.of(2026,12, 2, 11, 15);
        LocalDateTime atualizadoEm = LocalDateTime.of(2026, 12, 2, 11, 0);

        UsuarioJpaEntity entity = new UsuarioJpaEntity();
        entity.setId(id);
        entity.setNome("Maria da Silva");
        entity.setEmail("maria@emit.io");
        entity.setSenhaHash("hash_maria");
        entity.setDataCadastro(dataCadastro);
        entity.setAtivo(false);
        entity.setEmailConfirmado(false);
        entity.setTokenConfirmacao("1234");
        entity.setTokenRecuperacao("5678");
        entity.setTokenRecuperacaoExpira(tokenExpira);
        entity.setTentativasLogin(3);
        entity.setBloqueadoAte(bloqueadoAte);
        entity.setAtualizadoEm(atualizadoEm);

        Usuario usuario = UsuarioEntityMapper.toDomain(entity);

        assertEquals(id, usuario.getId());
        assertEquals("Maria da Silva", usuario.getNome());
        assertEquals("maria@emit.io", usuario.getEmail().endereco());
        assertEquals("hash_maria", usuario.getSenhaHash());
        assertEquals(dataCadastro, usuario.getDataCadastro());
        assertFalse(usuario.isAtivo());
        assertFalse(usuario.isEmailConfirmado());
        assertEquals("1234", usuario.getTokenConfirmacao());
        assertEquals("5678", usuario.getTokenRecuperacao());
        assertEquals(tokenExpira, usuario.getTokenRecuperacaoExpira());
        assertEquals(3, usuario.getTentativasLogin());
        assertEquals(bloqueadoAte, usuario.getBloqueadoAte());
        assertEquals(atualizadoEm, usuario.getAtualizadoEm());
    }

    @Test
    @DisplayName("Deve preservar todos os dados no mapeamento ida e volta.")
    void deveMapearIdaVolta() {
        Usuario original = Usuario.criarNovo("Carlos", new Email("carlos@emit.io"), "hash_carlos");

        Usuario reconstruido = UsuarioEntityMapper.toDomain(UsuarioEntityMapper.toJpaEntity(original));

        assertEquals(original.getId(), reconstruido.getId());
        assertEquals(original.getNome(), reconstruido.getNome());
        assertEquals(original.getEmail(), reconstruido.getEmail());
        assertEquals(original.getSenhaHash(), reconstruido.getSenhaHash());
        assertEquals(original.getTokenConfirmacao(), reconstruido.getTokenConfirmacao());
        assertNull(reconstruido.getTokenRecuperacao());
        assertNull(reconstruido.getTokenRecuperacaoExpira());
        assertNull(reconstruido.getBloqueadoAte());
        assertEquals(0, reconstruido.getTentativasLogin());
    }
}
