package io.emit;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Classe base para testes de integração (padrão Singleton Container).
 * Sobe um único PostgreSQL 16 via Testcontainers reutilizado por todas as subclasses;
 * @ServiceConnection injeta URL/usuário/senha no Spring automaticamente.
 */
@SpringBootTest
public abstract class AbstractIntegrationTest {

    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        postgres.start();
    }
}
