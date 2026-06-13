# Plataforma Acadêmica Assíncrona

Trabalho de **Arquitetura de Software** — Arquitetura Orientada a Eventos e Mensageria.

## Resumo

A aplicação simula o cadastro de alunos em uma plataforma acadêmica. A ação principal salva o aluno e registra um evento na **Transactional Outbox** (mesma transação no H2). Um publicador assíncrono (`OutboxPublisher`) envia o evento ao **RabbitMQ**, e um **Consumer** processa em segundo plano auditoria, histórico de tentativas, métricas, retry e DLQ — sem bloquear a resposta HTTP do cadastro.

## Tecnologias

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring AMQP
- RabbitMQ
- H2 Database
- Maven
- Postman

## Arquitetura resumida

```
POST /api/alunos
  → Controller
  → Service
  → Repository
  → H2
  → OutboxEvent
  → resposta 201
  → OutboxPublisher
  → RabbitMQ
  → Consumer
  → Auditoria / Tentativas / Métricas
```

- O **Controller** responde a ação principal (cadastro) ao cliente.
- O **RabbitMQ** não responde o usuário; apenas armazena e entrega mensagens.
- O **Consumer** executa tarefas secundárias de forma assíncrona, acionado pelo Spring AMQP quando há mensagem na fila.

Detalhes em [DOCUMENTACAO_TECNICA.md](DOCUMENTACAO_TECNICA.md).

## Diagrama de arquitetura

O diagrama de arquitetura mostra a separação entre o fluxo principal da API, a Transactional Outbox, o RabbitMQ e o Consumer assíncrono.

- **Principal:** [docs/diagramas/arquitetura-geral.png](docs/diagramas/arquitetura-geral.png)
- **Opcional (visão simplificada):** [docs/diagramas/Arquitetura_Fluxo.png](docs/diagramas/Arquitetura_Fluxo.png)

## Como rodar

### Pré-requisitos

1. **RabbitMQ** em execução (serviço local ou instalação padrão).
2. Painel de gerenciamento: http://localhost:15672 — usuário `guest`, senha `guest`.

### Build e execução

```bash
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

- API: http://localhost:8080  
- H2 Console: http://localhost:8080/h2-console — JDBC `jdbc:h2:mem:academico`, usuário `sa`, senha vazia.

## Postman

1. Importe `docs/postman_collection_plataforma_academica_assincrona.json`.
2. Variáveis da collection (já pré-configuradas):
   - `baseUrl` = `http://localhost:8080`
   - `eventId` = `cole-aqui-o-event-id` (atualizado automaticamente nos POST das pastas 01, 03 e 04)
   - `correlationId` = `cole-aqui-o-correlation-id` (mesmos POST)
3. Siga a ordem do [GUIA_APRESENTACAO.md](GUIA_APRESENTACAO.md) (§3 e §4). Na collection, execute as pastas **na ordem numérica**:

| Pasta | Conteúdo |
|-------|----------|
| **00 - Preparação** | Health, diagnóstico, consumer, métricas e outbox iniciais |
| **01 - Fluxo normal** | Cadastro, outbox, auditorias, tentativas |
| **02 - Consumer indisponível** | Pausar, cadastros, fila RabbitMQ, retomar |
| **03 - RabbitMQ indisponível e Outbox** | Parar RabbitMQ → cadastro → religar broker |
| **04 - Retry e DLQ** | `forcarErro=true`, histórico de tentativas |
| **05 - Carga e backlog** | 30 cadastros, backlog na Outbox |
| **06 - Diagnóstico e erros** | Erros 400 e 404 padronizados |
| **08 - Consultas gerais** | Endpoints avulsos por domínio |

## Endpoints principais

| Grupo | Método | Endpoint |
|-------|--------|----------|
| **Health / Diagnóstico** | GET | `/api/health`, `/api/diagnostico` |
| **Alunos** | POST, GET | `/api/alunos`, `/api/alunos?page=&size=` |
| **Consumer** | GET, POST | `/api/consumer/status`, `/api/consumer/pausar`, `/api/consumer/retomar` |
| **Outbox** | GET | `/api/outbox`, `/api/outbox/status`, `/api/outbox/{eventId}` |
| **Auditorias** | GET | `/api/auditorias?page=&size=` |
| **Tentativas** | GET | `/api/tentativas`, `/api/tentativas/{eventId}` |
| **Métricas** | GET | `/api/eventos/status` |
| **Testes de carga** | POST | `/api/testes/carga/alunos?quantidade=` |

Parâmetros de paginação (listagens): `page` (default 0), `size` (default 20, máximo 100).

## Documentos principais

| Documento | Conteúdo |
|-----------|----------|
| [DOCUMENTACAO_TECNICA.md](DOCUMENTACAO_TECNICA.md) | Arquitetura, fluxos, Outbox, retry, DLQ, falhas, disponibilidade, requisitos |
| [GUIA_APRESENTACAO.md](GUIA_APRESENTACAO.md) | Roteiro de 20 min, ordem Postman, falas, Q&A, plano B |
| [VALIDACAO_FINAL.md](VALIDACAO_FINAL.md) | Evidência de build e testes de fechamento (pastas Postman 00–06) |

## Entrega

- Código-fonte e `pom.xml`
- `README.md`, `DOCUMENTACAO_TECNICA.md`, `GUIA_APRESENTACAO.md`, `VALIDACAO_FINAL.md`
- `docs/postman_collection_plataforma_academica_assincrona.json`
- `docs/diagramas/arquitetura-geral.png`
