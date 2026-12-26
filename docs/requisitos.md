# Requisitos de Software — Emit

> Plataforma de emissão de NF-e/NFS-e para MEIs brasileiros

**Versão:** 1.1  
**Data:** Dezembro de 2026  
**Status:** Revisado (MVP v1.0 focado em NFS-e Padrão Nacional — ADN)

> **Nota de Escopo:** A versão **v1.0** foca exclusivamente na emissão de **NFS-e (serviços)** para MEIs via **Ambiente de Dados Nacional (Padrão Nacional NFS-e)**. A emissão de **NF-e (comércio/produtos via SEFAZ)** fica planejada para a **v2.0**.

**Legenda de Prioridade (MoSCoW):**
- `(MH)` **Must Have** — Essencial para o MVP (v1.0)
- `(SH)` **Should Have** — Planejado para v1.1 (Gestão Financeira, WhatsApp e Automações)
- `(CH)` **Could Have** — Melhorias futuras / v1.2+

---

## 1. Onboarding, Autenticação e Conta

| ID | Descrição |
|---|---|
| RF01 | O sistema deve permitir o cadastro de usuário com nome, e-mail e senha forte (mínimo 8 caracteres, contendo letra maiúscula, minúscula, número e caractere especial). (MH) |
| RF02 | O sistema deve enviar e-mail de confirmação após o cadastro com token de expiração de 24 horas, permitir reenvio do link e exigir confirmação antes do primeiro login. (MH) |
| RF03 | O sistema deve autenticar o usuário com e-mail e senha, retornando JWT de acesso (RS256) e refresh token rotativo. (MH) |
| RF04 | O sistema deve bloquear a conta temporariamente por 15 minutos após 5 tentativas consecutivas de login incorretas. (MH) |
| RF05 | O sistema deve permitir recuperação de senha via link enviado ao e-mail, com expiração de 30 minutos. (MH) |
| RF06 | O sistema deve permitir logout (revogação da sessão atual) e invalidar todas as sessões/refresh tokens ativos ao trocar ou redefinir a senha. (MH) |

---

## 2. Cadastro do MEI

| ID | Descrição |
|---|---|
| RF07 | O sistema deve permitir o cadastro dos dados fiscais do MEI: CNPJ, razão social, nome fantasia, inscrição municipal (IM), telefone, endereço completo com código IBGE do município, atividade principal (CNAE), data de abertura do MEI e ambiente fiscal (Homologação ou Produção). (MH) |
| RF08 | O sistema deve validar o CNPJ (dígitos verificadores e unicidade) antes de salvar. (MH) |
| RF09 | O sistema deve preencher o endereço e o código IBGE do município automaticamente a partir do CEP informado via API de consulta de CEP (ex.: ViaCEP/BrasilAPI). (MH) |
| RF10 | O sistema deve permitir que o MEI atualize seus dados cadastrais a qualquer momento, exceto o CNPJ. (MH) |

---

## 3. Gestão de Clientes (Tomadores)

| ID | Descrição |
|---|---|
| RF11 | O sistema deve permitir o cadastro de clientes PF e PJ com nome/razão social, CPF/CNPJ, e-mail, telefone/WhatsApp e endereço (endereço opcional para PF quando permitido pelo Padrão Nacional). (MH) |
| RF12 | O sistema deve validar CPF e CNPJ do cliente (dígitos verificadores) e garantir unicidade do documento por MEI antes de salvar. (MH) |
| RF13 | O sistema deve identificar automaticamente se o cliente é PF ou PJ com base no documento informado. (MH) |
| RF14 | O sistema deve permitir edição de dados do cliente, exceto CPF/CNPJ. (MH) |
| RF15 | O sistema deve permitir a inativação lógica de clientes, impedindo sua seleção em novas notas sem excluí-los permanentemente. (MH) |
| RF16 | O sistema deve permitir a reativação de clientes inativados. (MH) |

---

## 4. Certificado Digital A1

| ID | Descrição |
|---|---|
| RF17 | O sistema deve permitir o upload do certificado digital A1 do MEI nos formatos `.pfx` ou `.p12`. (MH) |
| RF18 | O sistema deve validar a senha e a integridade do certificado antes de armazená-lo. (MH) |
| RF19 | O sistema deve armazenar o arquivo do certificado **e sua senha** criptografados em repouso com AES-256-GCM (com IV único), nunca em texto plano. (MH) |
| RF20 | O sistema deve extrair e exibir titular (razão social/CNPJ), data de emissão e data de expiração do certificado após o upload. (MH) |
| RF21 | O sistema deve confirmar que o CNPJ do certificado corresponde ao MEI cadastrado antes de salvar. (MH) |
| RF22 | O sistema deve bloquear a emissão de notas quando não houver certificado ativo ou quando o certificado estiver vencido. (MH) |
| RF23 | O sistema deve enviar alertas de expiração do certificado com 60, 30 e 15 dias de antecedência por e-mail e WhatsApp. (SH) |

---

## 5. Emissão de NFS-e (Padrão Nacional — ADN)

| ID | Descrição |
|---|---|
| RF24 | O sistema deve permitir a emissão de NFS-e (serviços) com seleção de cliente, código de tributação nacional (LC 116), descrição do serviço, valor, competência e indicação opcional de retenção/alíquota de ISS (isento/fixo no DAS por padrão para MEI). (MH) |
| RF25 | O sistema deve calcular automaticamente o valor do ISS apenas quando houver retenção de ISS aplicável, mantendo valor zerado no regime padrão do MEI. (MH) |
| RF26 | O sistema deve gerar e assinar o XML da DPS (Declaração de Prestação de Serviço) com o certificado digital A1 do MEI antes do envio. (MH) |
| RF27 | O sistema deve enviar a DPS/NFS-e de forma assíncrona ao Ambiente de Dados Nacional (Padrão Nacional NFS-e), respeitando o ambiente configurado (Homologação ou Produção). (MH) |
| RF28 | O sistema deve armazenar e retornar número da NFS-e, chave de acesso e código de verificação após autorização. (MH) |
| RF29 | O sistema deve gerar/obter o PDF da nota (DANFSE) automaticamente após autorização e armazená-lo em Object Storage. (MH) |
| RF30 | O sistema deve enviar a nota fiscal em PDF por e-mail automaticamente ao cliente após autorização. (MH) |
| RF31 | O sistema deve enviar a nota fiscal em PDF por WhatsApp (WhatsApp Cloud API) automaticamente ao cliente após autorização. (SH) |
| RF32 | O sistema deve manter e expor o ciclo de status da nota: `RASCUNHO` → `AGUARDANDO_ENVIO` → `ENVIADA` → `AUTORIZADA`, `REJEITADA`, `FALHA_ENVIO` ou `CANCELADA` (consulta/polling no MVP; push em tempo real via WebSocket na v1.1). (MH) |
| RF33 | O sistema deve exibir o motivo da rejeição em linguagem clara e permitir correção dos dados e reenvio. (MH) |
| RF34 | O sistema deve garantir idempotência no envio por meio de `Idempotency-Key` fornecida pelo cliente na requisição — impedindo emissão de nota duplicada em cliques repetidos ou retries de rede. (MH) |
| RF35 | O sistema deve permitir o cancelamento de nota autorizada dentro do prazo legal, exigindo código e justificativa do cancelamento. (MH) |
| RF36 | O sistema deve notificar o cliente por e-mail sobre o cancelamento da nota. (MH) |
| RF37 | O sistema deve listar todas as notas do MEI com paginação e filtros por status, período e cliente. (MH) |
| RF38 | O sistema deve permitir o download do PDF (DANFSE) e do XML de qualquer nota autorizada. (MH) |

---

## 6. Gestão do DAS

| ID | Descrição |
|---|---|
| RF39 | O sistema deve criar automaticamente no dia 1º de cada mês o registro de DAS do MEI com valor base calculado e link oficial do PGMEI (emissão automática de boleto/código de barras via integração oficial Integra Contador/SERPRO prevista como evolução). (SH) |
| RF40 | O sistema deve exibir competência, valor devido, data de vencimento, status e código de barras/link de pagamento do DAS. (SH) |
| RF41 | O sistema deve permitir que o MEI marque o DAS como pago manualmente, registrando a data de pagamento. (SH) |
| RF42 | O sistema deve enviar alertas de vencimento do DAS com 10, 5 e 1 dia de antecedência por e-mail e WhatsApp. (SH) |
| RF43 | O sistema deve listar o histórico de DAS de todos os meses com status e data de pagamento. (SH) |

---

## 7. Painel de Faturamento

| ID | Descrição |
|---|---|
| RF44 | O sistema deve exibir o faturamento do mês atual e dos últimos 12 meses considerando apenas notas com status `AUTORIZADA`. (SH) |
| RF45 | O sistema deve exibir o total acumulado no ano e quanto falta para o teto anual do MEI (R$ 81.000,00 ou valor proporcional à data de abertura no primeiro ano) com barra de progresso visual. (SH) |
| RF46 | O sistema deve enviar alerta ao MEI quando o faturamento atingir 75%, 90% e 95% do limite anual aplicável. (SH) |
| RF47 | O sistema deve emitir alerta crítico ao atingir 100% do limite anual (risco de desenquadramento), oferecendo bloqueio opcional/configurável de novas emissões para não impedir o cumprimento de obrigações legais. (SH) |
| RF48 | O sistema deve listar as últimas notas emitidas com valor e status no painel. (SH) |

---

## 8. Notificações

| ID | Descrição |
|---|---|
| RF49 | O sistema deve permitir o reenvio manual da nota fiscal em PDF por e-mail ou WhatsApp a qualquer momento. (SH) |
| RF50 | O sistema deve registrar o histórico e o status de envio de cada notificação (`PENDENTE`, `ENVIADA`, `FALHOU`), tanto para o MEI quanto para o cliente destinatário, com retentativa automática de até 3 vezes em caso de falha. (MH) |

---

## Requisitos Não Funcionais

| ID | Descrição |
|---|---|
| RNF01 | O tempo de resposta de qualquer endpoint síncrono deve ser inferior a 2 segundos em condições normais (p95). (MH) |
| RNF02 | O processamento assíncrono de emissão de nota deve concluir em no máximo 10 segundos em condições normais do ADN. (MH) |
| RNF03 | O sistema deve ter disponibilidade mínima de 99,5% mensais em produção. (SH) |
| RNF04 | Toda comunicação externa deve ser via HTTPS/TLS 1.3. (MH) |
| RNF05 | Dados sensíveis (certificado digital A1 e sua senha) devem ser criptografados em repouso com AES-256-GCM; documentos fiscais (XML e PDF) devem ser armazenados em Object Storage (S3/R2/MinIO), mantendo apenas referências no PostgreSQL. (MH) |
| RNF06 | A autenticação deve ser stateless via JWT RS256 com refresh token rotativo armazenado com hash no banco. (MH) |
| RNF07 | O sistema deve aplicar rate limiting de 100 requisições/minuto por usuário autenticado (via Redis). (SH) |
| RNF08 | O sistema deve estar em conformidade com a LGPD — consentimento, portabilidade e direito ao esquecimento (respeitando obrigações legais de retenção fiscal). (SH) |
| RNF09 | Documentos fiscais (XML e DANFSE) devem ser retidos por no mínimo 5 anos conforme legislação tributária brasileira. (MH) |
| RNF10 | A cobertura de testes automatizados deve ser de no mínimo 80% nas camadas de domínio e aplicação. (SH) |
| RNF11 | A interface web deve ser responsiva — funcional em desktop, tablet e mobile. (MH) |
| RNF12 | O tempo de onboarding (cadastro até primeira nota emitida em homologação/produção) deve ser inferior a 5 minutos. (SH) |
| RNF13 | O sistema deve garantir isolamento multi-tenant rigoroso: toda consulta e mutação autenticada deve validar posse pelo `mei_id` do usuário, impedindo acesso cruzado entre contas (IDOR). (MH) |
| RNF14 | A publicação de eventos de emissão de NFS-e na fila RabbitMQ deve garantir consistência transacional (Outbox Pattern) e encaminhar falhas persistentes (após 3 tentativas com backoff exponencial) para Dead Letter Queue (DLQ). (MH) |
