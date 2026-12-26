<div align="center">
  <img src="docs/assets/emit-lockup.svg" alt="Emit" height="100" />
  <br/>
  <br/>

  [![Status](https://img.shields.io/badge/status-in%20development-yellow?style=flat-square&labelColor=1a1a1a)](.)
  [![License](https://img.shields.io/badge/license-BSL%201.1-blue?style=flat-square&labelColor=1a1a1a)](LICENSE)
  [![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&labelColor=1a1a1a&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
  [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?style=flat-square&labelColor=1a1a1a&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
  [![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&labelColor=1a1a1a&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
  [![React](https://img.shields.io/badge/React-18-61DAFB?style=flat-square&labelColor=1a1a1a&logo=react&logoColor=black)](https://react.dev/)

</div>

---

O **Emit** é uma plataforma SaaS que automatiza a emissão de notas fiscais de serviço (**NFS-e**) para microempreendedores individuais (**MEI**) via **Padrão Nacional (ADN)**. A ferramenta simplifica o processo fiscal, acompanha o pagamento mensal do DAS e oferece controle de faturamento em relação ao teto anual — substituindo portais governamentais ineficientes por uma interface única, confiável e acessível.

> Desenvolvido para mais de 15 milhões de MEIs no Brasil que perdem horas todos os meses com a emissão manual de notas fiscais.

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [API Reference](#api-reference)
- [Project Structure](#project-structure)
- [Roadmap](#roadmap)
- [License](#license)

---

## Overview

### O problema

Os MEIs (microempreendedores individuais) brasileiros são legalmente obrigados a emitir notas fiscais e a pagar um tributo mensal (DAS). O processo oficial envolve:

- Navegação por portais governamentais com experiência do usuário (UX) deficiente
- Preenchimento manual de dados fiscais e gerenciamento complexo de certificados digitais A1
- Acompanhamento dos prazos de vencimento do DAS sem lembretes automatizados
- Ausência de uma visão clara do faturamento anual em relação ao limite legal de R$ 81.000,00 (ou proporcional no 1º ano)

### O que o Emit faz

- Emite NF-e e NFS-e por meio de integração direta com a SEFAZ/prefeitura
- Assina arquivos XML utilizando o certificado digital A1 do próprio MEI (armazenado de forma criptografada)
- Envia o PDF da nota fiscal automaticamente ao cliente via e-mail e WhatsApp
- Gera lembretes do DAS com 10, 5 e 1 dia de antecedência da data de vencimento
- Monitora o faturamento acumulado no ano e emite alertas quando o valor se aproxima do limite anual do MEI

---

## Architecture

O Emit segue a **Clean Architecture**, tendo o **Domain-Driven Design (DDD)** como base. A regra de dependência é rigorosamente aplicada: as camadas externas dependem das camadas internas, nunca o contrário.

```
┌─────────────────────────────────────────┐
│              interfaces/                │  REST controllers, DTOs, mappers
│  ┌───────────────────────────────────┐  │
│  │           application/            │  │  Use cases, ports (in/out)
│  │  ┌─────────────────────────────┐  │  │
│  │  │          domain/            │  │  │  Entities, value objects, rules
│  │  └─────────────────────────────┘  │  │
│  └───────────────────────────────────┘  │
│              infrastructure/            │  JPA, ADN, messaging, storage, jobs
└─────────────────────────────────────────┘
```

As escolhas técnicas e arquiteturais importantes do projeto serão armazenadas em [`docs/adr/`](docs/adr/).

---

## Tech Stack

| Layer | Technology | Reason |
|-------|-----------|--------|
| Language | Java 21 | LTS, virtual threads, records |
| Framework | Spring Boot 3.x | Mature ecosystem, wide adoption |
| Security | Spring Security + JWT RS256 | Stateless auth, rotating refresh tokens |
| Database | PostgreSQL 16 + Flyway | ACID, JSONB, versioned migrations |
| Object Storage | AWS S3 / Cloudflare R2 (MinIO local) | XML & DANFSE storage (5-year fiscal retention) |
| Messaging | RabbitMQ + Outbox Pattern | Reliable async NFS-e dispatch, retry, DLQ |
| Cache / PubSub | Redis | Rate limiting (v1.2) and WebSocket Pub/Sub (v1.1) |
| Email | SMTP / SES / Resend (Mailpit local) | Account verification, password reset & DANFSE delivery |
| WhatsApp API | WhatsApp Cloud API (Meta) | Official API for DANFSE & alerts (v1.1) |
| Frontend | React 18 + TypeScript + Vite | Type safety, fast builds |
| UI Componentry | TailwindCSS / shadcn/ui | Clean and minimalist interface for the dashboard |
| PDF | iText 7 | DANFSE generation |
| XML Signing | Bouncy Castle + AES-256-GCM | A1 certificate operations & encryption at rest |
| Testing | JUnit 5 + Mockito + Testcontainers | Unit + integration coverage |
| Infra | Docker + Railway → AWS | Simple start, clear migration path |

---

## API Reference

Documentação da API disponível via Swagger UI quando rodando localmente:
`http://localhost:8080/swagger-ui.html`

Endpoints:
```
POST   /api/v1/auth/registrar
POST   /api/v1/auth/confirmar-email
POST   /api/v1/auth/reenviar-confirmacao
POST   /api/v1/auth/login
POST   /api/v1/auth/refresh
POST   /api/v1/auth/logout
POST   /api/v1/auth/esqueci-senha
POST   /api/v1/auth/redefinir-senha

POST   /api/v1/mei
GET    /api/v1/mei/me
PUT    /api/v1/mei/me

GET    /api/v1/clientes
POST   /api/v1/clientes
PUT    /api/v1/clientes/{id}
PATCH  /api/v1/clientes/{id}/inativar
PATCH  /api/v1/clientes/{id}/reativar

POST   /api/v1/certificados
GET    /api/v1/certificados/ativo

GET    /api/v1/notas
POST   /api/v1/notas
GET    /api/v1/notas/{id}
GET    /api/v1/notas/{id}/pdf
GET    /api/v1/notas/{id}/xml
POST   /api/v1/notas/{id}/cancelar
POST   /api/v1/notas/{id}/reenviar

GET    /api/v1/das
POST   /api/v1/das/{id}/pagar

GET    /api/v1/faturamento
```

---

## Project Structure

```
emit/
├── emit-api/                        # Spring Boot backend
│   └── src/main/java/io/emit/
│       ├── domain/
│       │   ├── entity/              # Usuario, RefreshToken, Mei, NotaFiscal, Das, Cliente...
│       │   ├── valueobject/         # Email, Cnpj, DocumentoFiscal, Endereco, Competencia...
│       │   ├── enums/               # StatusNotaFiscal, AmbienteFiscal, TipoPessoa...
│       │   ├── exception/           # Domain exceptions
│       │   └── repository/          # Repository port interfaces
│       ├── application/
│       │   ├── usecase/             # RegistrarUsuarioUseCase, EmitirNotaFiscalUseCase...
│       │   └── port/
│       │       └── out/             # Outbound port interfaces (Email, ADN, Storage, Crypto...)
│       ├── infrastructure/
│       │   ├── persistence/         # JPA entities, mappers, repositories & Outbox
│       │   ├── security/            # JWT RS256, BCrypt, AES-256-GCM, filters
│       │   ├── adn/                 # Padrão Nacional NFS-e (ADN) client & XML signer
│       │   ├── storage/             # Object Storage (S3 / R2 / MinIO)
│       │   ├── external/            # ViaCEP client
│       │   ├── messaging/           # RabbitMQ Outbox relay & consumers
│       │   ├── email/               # SMTP / Mailpit adapter
│       │   ├── whatsapp/            # WhatsApp Cloud API adapter (v1.1)
│       │   └── job/                 # Scheduled jobs
│       └── interfaces/
│           ├── rest/                # REST controllers & GlobalExceptionHandler
│           ├── dto/                 # Request/response DTOs
│           └── mapper/              # Domain <-> DTO mappers
├── emit-web/                        # React + TypeScript frontend
│   └── src/
│       ├── components/
│       ├── pages/
│       ├── hooks/
│       ├── services/                # API clients
│       └── types/
├── docs/
│   ├── requisitos.md                # Requisitos funcionais e não funcionais
│   ├── backlog.md                   # Backlog Kanban e User Stories
│   ├── arquitetura/
│   │   └── puml/                    # Diagramas UML em PlantUML
│   └── assets/
├── docker-compose.yml
├── .env.example
└── README.md
```

---

## Roadmap

### v1.0 — Core MVP (NFS-e Padrão Nacional)
- [ ] Autenticação JWT RS256, confirmação de e-mail, recuperação de senha e cadastro do MEI
- [ ] Gestão de clientes (PF/PJ)
- [ ] Upload e criptografia AES-256-GCM do Certificado Digital A1 (arquivo + senha)
- [ ] Emissão e cancelamento de NFS-e via Padrão Nacional (ADN) com idempotência e Outbox Pattern
- [ ] Armazenamento de XML/PDF (DANFSE) em Object Storage e envio automático por e-mail

### v1.1 — Experiência Completa & Gestão Financeira
- [ ] Envio automático e reenvio manual de NFS-e via WhatsApp Cloud API
- [ ] Atualização de status da nota em tempo real via WebSocket + Redis Pub/Sub
- [ ] Acompanhamento mensal do DAS e lembretes de vencimento
- [ ] Dashboard de faturamento com alerta de limite anual (e proporcional no 1º ano)

### v1.2 — Alertas, Escala & Conformidade
- [ ] Alertas de expiração do Certificado Digital A1 (60, 30 e 15 dias)
- [ ] Rate limiting com Redis, conformidade LGPD e cobertura de testes ≥ 80%

### v2.0 — Expansão Fiscal & Ecossistema
- [ ] Emissão de NF-e (comércio/produtos via SEFAZ)
- [ ] Assistente conversacional via WhatsApp
- [ ] Aplicativo mobile (React Native) e API Pública para contadores

---

## License

Distributed under the [Business Source License 1.1](LICENSE).  
Commercial use requires explicit permission from the author.  
See `LICENSE` for the full terms.
