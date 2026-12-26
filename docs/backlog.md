# Backlog — Emit

> Plataforma de emissão de NF-e/NFS-e para MEIs brasileiros

**Versão:** 1.1  
**Data:** Dezembro de 2026  
**Metodologia:** Kanban  
**Status:** Em refinamento

---

## Visão de Releases

- **v1.0 — MVP Enxuto (Fases 1 a 3):** Cadastro/Auth, Cadastro do MEI, Clientes, Certificado A1, Emissão e Cancelamento de NFS-e (Padrão Nacional), PDF em Object Storage e envio automático por E-mail.
- **v1.1 — Experiência Completa & Financeiro (Fases 4 e 5):** WhatsApp Cloud API, WebSocket em tempo real, Reenvio manual, Gestão do DAS e Painel de Faturamento com alertas de teto.
- **v1.2 — Alertas, Escala e Conformidade (Fase 6):** Alertas de vencimento do certificado A1, Rate Limiting (Redis), LGPD e cobertura de testes.
- **v2.0 — Expansão Fiscal:** Emissão de NF-e (comércio/produtos via SEFAZ), app mobile e API pública.

---

## Fase 1 — Fundação (MVP v1.0)

> Objetivo: usuário consegue se cadastrar, confirmar e-mail, autenticar com JWT RS256, cadastrar seu MEI e atualizar seus dados com isolamento multi-tenant.

| ID    | Nome                        | Tipo          | Prioridade | Status     | Descrição                                                                                                                                      | US   |
| ----- | --------------------------- | ------------- | ---------- | ---------- | ---------------------------------------------------------------------------------------------------------------------------------------------- | ---- |
| RF01  | Cadastro de usuário         | Funcional     | Must       | Concluído | Cadastro com nome, e-mail e senha forte (pendente pequenos ajustes de Clean Architecture/DTO).                                                 | US01 |
| RF02  | Confirmação de e-mail       | Funcional     | Must       | Pendente   | Envio de e-mail de confirmação com token (24h), reenvio do link e bloqueio de acesso antes da verificação.                                     | US02 |
| RF03  | Login com JWT               | Funcional     | Must       | Pendente   | Autenticação com e-mail e senha retornando JWT de acesso (RS256) e refresh token rotativo.                                                     | US03 |
| RF04  | Bloqueio por tentativas     | Funcional     | Must       | Pendente   | Bloqueio da conta por 15 minutos após 5 tentativas consecutivas de login incorretas.                                                           | US03 |
| RF05  | Recuperação de senha        | Funcional     | Must       | Pendente   | Recuperação de senha via link enviado ao e-mail com expiração de 30 minutos.                                                                   | US04 |
| RF06  | Logout e invalidação        | Funcional     | Must       | Pendente   | Logout manual e invalidação de todos os refresh tokens ativos ao trocar ou redefinir a senha.                                                  | US04 |
| RF07  | Cadastro do MEI             | Funcional     | Must       | Pendente   | Cadastro de CNPJ, razão social, nome fantasia, IM, telefone, endereço + código IBGE, CNAE, data de abertura e ambiente (Homologação/Produção). | US05 |
| RF08  | Validação de CNPJ           | Funcional     | Must       | Pendente   | Validação dos dígitos verificadores e unicidade do CNPJ antes de salvar.                                                                       | US05 |
| RF09  | Preenchimento por CEP       | Funcional     | Must       | Pendente   | Preenchimento automático de endereço e código IBGE via API de CEP (ViaCEP/BrasilAPI).                                                          | US05 |
| RF10  | Atualização de dados do MEI | Funcional     | Must       | Pendente   | Atualização dos dados cadastrais do MEI a qualquer momento (exceto CNPJ).                                                                      | US06 |
| RNF04 | HTTPS obrigatório           | Não Funcional | Must       | Pendente   | Toda comunicação externa via HTTPS/TLS 1.3.                                                                                                    | —    |
| RNF06 | JWT RS256                   | Não Funcional | Must       | Pendente   | Autenticação stateless via JWT RS256 com refresh token rotativo com hash no banco.                                                             | —    |
| RNF13 | Isolamento multi-tenant     | Não Funcional | Must       | Pendente   | Todas as consultas e mutações autenticadas validam posse pelo `mei_id` do usuário.                                                             | —    |

---

## Fase 2 — Clientes e Certificado Digital A1 (MVP v1.0)

> Objetivo: MEI consegue gerenciar seus clientes (tomadores) e fazer upload seguro do certificado digital A1, habilitando a assinatura de notas.

| ID    | Nome                              | Tipo          | Prioridade | Descrição                                                                                            | US   |
| ----- | --------------------------------- | ------------- | ---------- | ---------------------------------------------------------------------------------------------------- | ---- |
| RF11  | Cadastro de cliente               | Funcional     | Must       | Cadastro de clientes PF/PJ com nome, CPF/CNPJ, e-mail, telefone e endereço (opcional para PF).       | US07 |
| RF12  | Validação e unicidade de CPF/CNPJ | Funcional     | Must       | Validação de dígitos verificadores e unicidade de `cpf_cnpj` por MEI.                                | US07 |
| RF13  | Identificação PF/PJ automática    | Funcional     | Must       | Identificação automática de PF ou PJ com base no documento informado.                                | US07 |
| RF14  | Edição de cliente                 | Funcional     | Must       | Edição de dados do cliente, exceto CPF/CNPJ.                                                         | US08 |
| RF15  | Inativação lógica de cliente      | Funcional     | Must       | Inativação impedindo seleção em novas notas sem exclusão física.                                     | US09 |
| RF16  | Reativação de cliente             | Funcional     | Must       | Reativação de clientes inativados.                                                                   | US09 |
| RF17  | Upload do certificado A1          | Funcional     | Must       | Upload de certificado `.pfx` ou `.p12`.                                                              | US10 |
| RF18  | Validação da senha do certificado | Funcional     | Must       | Validação da senha e integridade do certificado antes do armazenamento.                              | US10 |
| RF19  | Armazenamento criptografado       | Funcional     | Must       | Criptografia AES-256-GCM (com IV único) do arquivo do certificado **e de sua senha**.                | US10 |
| RF20  | Exibição de metadados do A1       | Funcional     | Must       | Exibição de titular, data de emissão e data de expiração do certificado após o upload.               | US11 |
| RF21  | Validação de CNPJ do certificado  | Funcional     | Must       | Confirmação de que o CNPJ do certificado pertence ao MEI cadastrado.                                 | US10 |
| RF22  | Bloqueio por certificado vencido  | Funcional     | Must       | Bloqueio da emissão de notas quando não houver certificado ativo ou quando estiver vencido.          | US11 |
| RNF05 | Criptografia e Object Storage     | Não Funcional | Must       | Certificado/senha cifrados com AES-256-GCM; preparação de Object Storage (S3/R2/MinIO) para XML/PDF. | —    |

---

## Fase 3 — Emissão e Cancelamento de NFS-e + E-mail (MVP v1.0 — Core)

> Objetivo: MEI consegue emitir NFS-e pelo Padrão Nacional (Homologação/Produção), acompanhar status, baixar PDF/XML, enviar automaticamente por e-mail ao cliente e cancelar nota autorizada.

| ID    | Nome                              | Tipo          | Prioridade | Descrição                                                                                                      | US   |
| ----- | --------------------------------- | ------------- | ---------- | -------------------------------------------------------------------------------------------------------------- | ---- |
| RF24  | Emissão de NFS-e (Padrão Nacional)| Funcional     | Must       | Emissão com cliente, código LC 116, descrição, valor, competência e ISS opcional (padrão isento MEI).          | US12 |
| RF25  | Cálculo condicional de ISS        | Funcional     | Must       | Cálculo automático de ISS apenas quando houver retenção aplicável.                                             | US12 |
| RF26  | Assinatura do XML (DPS)           | Funcional     | Must       | Geração e assinatura do XML da DPS com o certificado A1 do MEI.                                                | US12 |
| RF27  | Envio assíncrono ao ADN           | Funcional     | Must       | Envio da DPS ao Ambiente de Dados Nacional (Homologação/Produção) via RabbitMQ com retry/backoff e DLQ.        | US12 |
| RF28  | Retorno da autorização            | Funcional     | Must       | Armazenamento e retorno de número, chave de acesso e código de verificação após autorização.                   | US13 |
| RF29  | PDF (DANFSE) em Object Storage    | Funcional     | Must       | Geração/obtenção automática do PDF DANFSE e armazenamento de XML/PDF em Object Storage.                        | US13 |
| RF30  | Envio automático por e-mail       | Funcional     | Must       | Envio automático do PDF da nota por e-mail ao cliente após autorização.                                        | US16 |
| RF32  | Ciclo de status da nota (polling) | Funcional     | Must       | Exposição do status (`RASCUNHO` → `AGUARDANDO_ENVIO` → `ENVIADA` → `AUTORIZADA`/`REJEITADA`/`FALHA_ENVIO`).    | US13 |
| RF33  | Motivo de rejeição e reenvio      | Funcional     | Must       | Exibição clara do motivo da rejeição e permissão para corrigir e reenviar.                                     | US14 |
| RF34  | Idempotência via cliente          | Funcional     | Must       | Deduplicação via `Idempotency-Key` enviada pelo cliente na requisição — impossível emitir nota duplicada.      | US12 |
| RF35  | Cancelamento de NFS-e             | Funcional     | Must       | Cancelamento de nota autorizada dentro do prazo legal com código e justificativa obrigatórios.                 | US19 |
| RF36  | Notificação de cancelamento       | Funcional     | Must       | Envio de e-mail ao cliente informando o cancelamento da nota.                                                  | US19 |
| RF37  | Listagem paginada com filtros     | Funcional     | Must       | Listagem de notas com paginação e filtros por status, período e cliente.                                       | US15 |
| RF38  | Download de PDF e XML             | Funcional     | Must       | Download do PDF (DANFSE) e do XML assinado/autorizado via Object Storage.                                      | US13 |
| RF50  | Rastreio e retry de notificações  | Funcional     | Must       | Registro do status de envio (MEI e cliente) e retentativa automática até 3x.                                   | US18 |
| RNF01 | Latência de endpoints             | Não Funcional | Must       | Resposta síncrona inferior a 2s (p95).                                                                         | —    |
| RNF02 | Tempo de emissão assíncrona       | Não Funcional | Must       | Emissão confirmada em até 10s em condições normais do ADN.                                                     | —    |
| RNF09 | Retenção fiscal (5 anos)          | Não Funcional | Must       | Retenção de XML e DANFSE no Object Storage por no mínimo 5 anos.                                               | —    |
| RNF11 | Interface responsiva              | Não Funcional | Must       | Frontend web funcional em desktop, tablet e mobile.                                                            | —    |
| RNF14 | Outbox Pattern + DLQ              | Não Funcional | Must       | Publicação consistente entre PostgreSQL e RabbitMQ com DLQ após 3 falhas.                                      | —    |

---

## Fase 4 — WhatsApp, Tempo Real e Reenvio Manual (v1.1)

> Objetivo: elevar a experiência do MEI e do cliente com entrega automática via WhatsApp Cloud API, status push em tempo real via WebSocket e reenvio sob demanda.

| ID   | Nome                                | Tipo      | Prioridade | Descrição                                                                                         | US   |
| ---- | ----------------------------------- | --------- | ---------- | ------------------------------------------------------------------------------------------------- | ---- |
| RF31 | Envio automático por WhatsApp       | Funcional | Should     | Envio automático do PDF da NFS-e via WhatsApp Cloud API ao cliente após autorização.              | US17 |
| RF32 | Push de status em tempo real (WS)   | Funcional | Should     | Atualização em tempo real do status da nota no frontend via WebSocket (+ Redis Pub/Sub).          | US13 |
| RF49 | Reenvio manual ao cliente           | Funcional | Should     | Reenvio manual do PDF da nota por e-mail ou WhatsApp a qualquer momento.                          | US18 |

---

## Fase 5 — Gestão do DAS e Painel de Faturamento (v1.1)

> Objetivo: MEI tem visibilidade financeira completa — acompanha faturamento em relação ao teto anual (ou proporcional) e recebe lembretes do DAS.

| ID    | Nome                              | Tipo          | Prioridade | Descrição                                                                                                      | US   |
| ----- | --------------------------------- | ------------- | ---------- | -------------------------------------------------------------------------------------------------------------- | ---- |
| RF39  | Registro mensal automático do DAS | Funcional     | Should     | Job no dia 1º cria DAS mensal com valor base e link PGMEI (código de barras via Integra Contador como evolução).| US20 |
| RF40  | Exibição do DAS                   | Funcional     | Should     | Exibição de competência, valor, vencimento, status e código de barras/link de pagamento.                       | US20 |
| RF41  | Marcar DAS como pago              | Funcional     | Should     | Marcação manual do DAS como pago com data de pagamento.                                                        | US21 |
| RF42  | Alertas de vencimento do DAS      | Funcional     | Should     | Alertas de vencimento com 10, 5 e 1 dia de antecedência por e-mail e WhatsApp.                                 | US22 |
| RF43  | Histórico do DAS                  | Funcional     | Should     | Listagem do histórico mensal de DAS com status e data de pagamento.                                            | US23 |
| RF44  | Faturamento mensal e 12 meses     | Funcional     | Should     | Exibição do faturamento do mês atual e dos últimos 12 meses (apenas notas `AUTORIZADA`).                       | US24 |
| RF45  | Progresso do limite anual MEI     | Funcional     | Should     | Acumulado no ano e saldo até o teto de R$ 81.000,00 (ou proporcional no 1º ano) com barra de progresso.       | US25 |
| RF46  | Alertas de limite de faturamento  | Funcional     | Should     | Alertas ao MEI ao atingir 75%, 90% e 95% do limite anual aplicável.                                            | US26 |
| RF47  | Alerta crítico / bloqueio em 100% | Funcional     | Should     | Alerta crítico ao atingir 100% do limite, com bloqueio opcional/configurável de novas emissões.                | US26 |
| RF48  | Últimas notas no painel           | Funcional     | Should     | Listagem resumida das últimas notas emitidas com valor e status.                                               | US24 |
| RNF03 | Disponibilidade mínima            | Não Funcional | Should     | Disponibilidade mínima de 99,5% mensais em produção.                                                           | —    |

---

## Fase 6 — Alertas de Certificado, Escala e Conformidade (v1.2)

> Objetivo: avisos preventivos de expiração do certificado A1, proteção contra abuso com Redis, conformidade LGPD e qualidade consolidada.

| ID    | Nome                                | Tipo          | Prioridade | Descrição                                                                                            | US   |
| ----- | ----------------------------------- | ------------- | ---------- | ---------------------------------------------------------------------------------------------------- | ---- |
| RF23  | Alertas de expiração do certificado | Funcional     | Should     | Alertas de expiração do A1 com 60, 30 e 15 dias de antecedência por e-mail e WhatsApp.               | US27 |
| RNF07 | Rate limiting (Redis)               | Não Funcional | Should     | Rate limiting de 100 requisições/minuto por usuário autenticado.                                     | —    |
| RNF08 | Conformidade com LGPD               | Não Funcional | Should     | Consentimento, portabilidade e direito ao esquecimento (preservando retenção fiscal de 5 anos).      | —    |
| RNF10 | Cobertura de testes                 | Não Funcional | Should     | Cobertura mínima de 80% nas camadas de domínio e aplicação.                                          | —    |
| RNF12 | Tempo de onboarding                 | Não Funcional | Should     | Onboarding completo (cadastro até primeira nota emitida) em menos de 5 minutos.                      | —    |

---

## User Stories

| ID | Descrição |
|---|---|
| US01 | Como MEI, eu quero criar uma conta com nome, e-mail e senha forte, para que eu possa acessar a plataforma e gerenciar minhas notas fiscais. |
| US02 | Como MEI, eu quero confirmar meu e-mail após o cadastro (e poder reenviar o link se expirar), para que minha conta fique segura e ativa. |
| US03 | Como MEI cadastrado, eu quero fazer login com e-mail e senha com proteção contra força bruta, para que eu possa acessar minha conta com segurança. |
| US04 | Como MEI, eu quero recuperar minha senha via e-mail e poder encerrar minhas sessões ativas, para manter o controle de acesso da minha conta. |
| US05 | Como MEI, eu quero cadastrar meu CNPJ, inscrição municipal, endereço e CNAE, para que o sistema possa emitir NFS-e corretamente pelo Padrão Nacional. |
| US06 | Como MEI, eu quero atualizar meus dados cadastrais, para que minhas informações fiscais estejam sempre corretas. |
| US07 | Como MEI, eu quero cadastrar meus clientes PF e PJ, para que eu possa selecionar o tomador ao emitir uma nota fiscal. |
| US08 | Como MEI, eu quero editar os dados de um cliente, para que minha base esteja sempre atualizada. |
| US09 | Como MEI, eu quero inativar ou reativar um cliente, para que minha lista fique organizada sem perder o histórico de notas. |
| US10 | Como MEI, eu quero fazer upload seguro do meu certificado digital A1, para que o sistema possa assinar minhas notas fiscais automaticamente. |
| US11 | Como MEI, eu quero visualizar a data de expiração do meu certificado digital, para que eu possa renová-lo antes de perder a capacidade de emitir notas. |
| US12 | Como MEI prestador de serviços, eu quero emitir uma NFS-e pelo Padrão Nacional sem risco de duplicidade, para comprovar a prestação de serviço ao meu cliente. |
| US13 | Como MEI, eu quero acompanhar o status da nota e baixar o PDF (DANFSE) e o XML após autorização, para ter controle das minhas emissões. |
| US14 | Como MEI, eu quero ver o motivo da rejeição da nota em linguagem clara e corrigi-la, para resolver o problema sem depender de suporte. |
| US15 | Como MEI, eu quero filtrar e paginar minhas notas por status, período e cliente, para encontrar rapidamente o que preciso. |
| US16 | Como MEI, eu quero que o sistema envie a nota em PDF por e-mail automaticamente ao meu cliente, para não precisar fazer isso manualmente. |
| US17 | Como MEI, eu quero que o sistema envie a nota em PDF por WhatsApp automaticamente ao meu cliente, para que ele receba de forma rápida. |
| US18 | Como MEI, eu quero acompanhar o status de envio das notificações e reenviar manualmente uma nota por e-mail ou WhatsApp, para garantir que o cliente recebeu. |
| US19 | Como MEI, eu quero cancelar uma nota fiscal autorizada informando o motivo legal, para corrigir um lançamento incorreto. |
| US20 | Como MEI, eu quero visualizar o DAS de cada mês com valor, vencimento e link/código de pagamento, para manter minha situação fiscal regular. |
| US21 | Como MEI, eu quero marcar o DAS como pago, para manter meu histórico de pagamentos atualizado. |
| US22 | Como MEI, eu quero ser avisado antes do vencimento do DAS, para evitar multas e juros por atraso. |
| US23 | Como MEI, eu quero consultar o histórico de DAS de todos os meses, para acompanhar minha regularidade fiscal. |
| US24 | Como MEI, eu quero visualizar meu faturamento mensal e anual, para acompanhar a evolução do meu negócio. |
| US25 | Como MEI, eu quero ver quanto falta para atingir o teto do MEI (anual ou proporcional), para me planejar antes de ultrapassar o limite. |
| US26 | Como MEI, eu quero ser alertado quando estiver próximo ou atingir 100% do limite anual, para tomar decisões antes do desenquadramento. |
| US27 | Como MEI, eu quero ser avisado quando meu certificado digital A1 estiver próximo do vencimento, para renová-lo a tempo. |

---

_Documento mantido em `/docs/backlog.md` — atualizar a cada nova entrega._
