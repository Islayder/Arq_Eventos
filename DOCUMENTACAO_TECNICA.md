# Documentação Técnica — Plataforma Acadêmica Assíncrona

Referência técnica completa da solução. Para apresentação em sala, use [GUIA_APRESENTACAO.md](GUIA_APRESENTACAO.md).

---

## 1. Objetivo da solução

Demonstrar, de forma didática, uma **arquitetura orientada a eventos e mensageria assíncrona**: cadastro rápido via API REST, publicação de eventos via broker (RabbitMQ), processamento em segundo plano com resiliência (Transactional Outbox, retry, DLQ) e rastreabilidade ponta a ponta (`eventId`, `correlationId`, auditoria, tentativas, diagnóstico).

---

## 2. Problema arquitetural

No cadastro de um aluno:

- **Ação principal:** persistir o aluno e confirmar ao usuário rapidamente.
- **Tarefas secundárias:** auditoria, notificação simulada, integrações futuras, métricas — mais lentas ou sujeitas a falha.

Sem mensageria, tudo ficaria **acoplado e síncrono**: a API esperaria o processamento secundário; uma falha na notificação poderia impedir o cadastro. Com mensageria, o **fluxo principal** (HTTP 201) fica separado do **processamento secundário** (consumer assíncrono).

---

## 3. Visão geral da arquitetura

**Diagrama visual:** [docs/diagramas/arquitetura-geral.png](docs/diagramas/arquitetura-geral.png) *(visão simplificada opcional: [Arquitetura_Fluxo.png](docs/diagramas/Arquitetura_Fluxo.png))*

| Componente | Papel |
|------------|-------|
| Cliente / Postman | Dispara requisições HTTP |
| API Spring Boot | Expõe REST, valida entrada |
| Controller | Recebe HTTP, delega ao Service |
| Service | Regras de negócio, transação cadastro + Outbox |
| Repository | Persistência JPA |
| H2 | Banco em memória (alunos, outbox, auditoria, tentativas) |
| Transactional Outbox | Tabela `outbox_events` — evento salvo com o aluno |
| OutboxPublisher | Scheduler publica eventos pendentes |
| AlunoEventProducer | Publica mensagem AMQP |
| RabbitMQ | Broker — exchange, filas, roteamento |
| Exchange | `academico.events` |
| Routing key | `aluno.cadastrado` |
| Fila principal | `fila.aluno-cadastrado` |
| Fila retry | `fila.aluno-cadastrado.retry` (TTL 5s) |
| Fila DLQ | `fila.aluno-cadastrado.dlq` |
| Consumer | `AlunoCadastradoConsumer` — `@RabbitListener` |
| Auditoria | Registro final por `eventId` |
| Tentativas | Histórico de cada tentativa de processamento |
| Diagnóstico | `GET /api/diagnostico` — saúde API, banco, broker, backlog |

```
Cliente → Controller → Service → Repository → H2
                              ↘ OutboxEvent (mesma transação)
Controller → 201

OutboxPublisher → Producer → RabbitMQ → Consumer → Auditoria / Tentativas
```

---

## 4. Fluxo principal de cadastro

1. Cliente chama `POST /api/alunos`.
2. **Controller** recebe e valida o body (`AlunoRequest`).
3. **Service** verifica e-mail duplicado, monta entidade e evento.
4. **Repository** salva o **Aluno** no H2.
5. **Service** salva **OutboxEvent** (`PENDENTE`) na **mesma transação** (`@Transactional`).
6. **Controller** responde **201** com dados do aluno, `eventId` e `correlationId`.
7. **OutboxPublisher** (scheduler) lê eventos pendentes e chama o **Producer**.
8. **Producer** publica `AlunoCadastradoEvent` na exchange `academico.events` com routing key `aluno.cadastrado`.
9. **RabbitMQ** roteia para `fila.aluno-cadastrado`.
10. **Consumer** é invocado pelo **Spring AMQP** ao detectar mensagem na fila (não é chamado pelo Controller).
11. Consumer processa (ou simula falha com `forcarErro=true`), registra **auditoria** e **tentativas**.

**Importante:**

- O **RabbitMQ não responde o usuário**.
- A resposta HTTP **não depende** do término do Consumer.
- O Consumer **não é invocado** pela API; o framework entrega a mensagem ao listener.

---

## 5. Mensageria com RabbitMQ

| Conceito | Valor no projeto |
|----------|------------------|
| Broker | RabbitMQ (AMQP) |
| Exchange | `academico.events` (topic) |
| Routing key | `aluno.cadastrado` |
| Fila principal | `fila.aluno-cadastrado` |
| Fila retry | `fila.aluno-cadastrado.retry` |
| DLX | `academico.events.dlx` |
| DLQ | `fila.aluno-cadastrado.dlq` |
| Producer | `AlunoEventProducer` (via OutboxPublisher) |
| Consumer | `AlunoCadastradoConsumer` |
| Binding | Fila principal ligada à exchange com routing key |

Mensagens são **duráveis**; o consumer usa **ack manual** após processamento bem-sucedido.

---

## 6. Transactional Outbox

### Por que foi usada

Garantir que o evento **não se perca** se o RabbitMQ estiver indisponível no momento do cadastro: aluno e evento ficam no H2 na mesma transação; a publicação ocorre depois, de forma assíncrona.

### Problema que resolve

Publicação direta no broker após o `save` do aluno: se o broker cair entre o commit e o `publish`, o aluno existe sem mensagem. Com Outbox, o evento está persistido e será republicado.

### Status

| Status | Significado |
|--------|-------------|
| `PENDENTE` | Aguardando primeira publicação |
| `PUBLICADO` | Enviado ao RabbitMQ com sucesso |
| `FALHA_TEMPORARIA` | Falha ao publicar (ex.: broker fora) — **republicável** |
| `FALHA_DEFINITIVA` | Payload inválido — não republicável |

### Configuração

- `academico.outbox.fixed-delay-ms=3000` — intervalo entre ciclos do scheduler
- `academico.outbox.batch-size=10` — eventos processados por ciclo

### Comportamento

- Eventos `PENDENTE` e `FALHA_TEMPORARIA` são buscados em ordem (`criadoEm`) e republicados.
- Payload inválido na desserialização → `FALHA_DEFINITIVA` + log `[OUTBOX][DESERIALIZATION_ERROR]`.

---

## 7. Políticas de retry

### 7.1 Retry da Outbox

- Ocorre **antes** da mensagem chegar ao RabbitMQ de forma estável.
- Protege contra **RabbitMQ indisponível** ou falha de publicação.
- Status `PENDENTE` e `FALHA_TEMPORARIA` permanecem na tabela; `tentativasPublicacao` é incrementado.
- Quando o broker volta, o **OutboxPublisher** publica e marca `PUBLICADO`.
- **Não há limite rígido** de tentativas na Outbox (cenário didático); o evento não é descartado por falha temporária de broker.

### 7.2 Retry do Consumer

- Ocorre **depois** que a mensagem está no RabbitMQ.
- Falha no processamento (ex.: `forcarErro=true`) → registro de tentativa, **ack** da mensagem original, envio para **fila retry** (TTL 5s).
- Limite configurável: `academico.messaging.max-tentativas=3`.
- Após esgotar tentativas → **DLQ**.
- Histórico em `TentativaProcessamentoEvento`: `PROCESSAMENTO_INICIADO`, `FALHA_NA_TENTATIVA`, `ENVIADO_PARA_RETRY`, `PROCESSADO_COM_SUCESSO`, `ENVIADO_PARA_DLQ`.

---

## 8. DLQ (Dead Letter Queue)

- Fila: `fila.aluno-cadastrado.dlq`, via exchange `academico.events.dlx`.
- Recebe mensagens que **esgotaram** as tentativas no consumer.
- Evita bloquear a fila principal com mensagens “envenenadas”.
- Permite análise posterior sem reprocessar automaticamente.
- Demonstração: `POST /api/alunos` com `"forcarErro": true` → após ~3 tentativas, mensagem na DLQ e auditoria `ENVIADO_PARA_DLQ`.

---

## 9. Tratamento de falhas

| Cenário | O que acontece | Como o sistema trata | Como demonstrar |
|---------|----------------|----------------------|-----------------|
| Consumer indisponível (pausado) | Mensagens acumulam no RabbitMQ | API e Outbox seguem; broker segura fila | `POST /api/consumer/pausar`, cadastros, painel RabbitMQ, `retomar` |
| RabbitMQ indisponível | Publicação falha | Outbox `FALHA_TEMPORARIA`; republica ao voltar | Parar serviço RabbitMQ, `POST /api/alunos`, `GET /api/diagnostico` |
| Erro no processamento do Consumer | Exceção simulada | Retry → DLQ; tentativas persistidas | `forcarErro=true`, `GET /api/tentativas/{eventId}` |
| Erro de validação | Body inválido | HTTP 400, `VALIDATION_ERROR` | POST com `nome` vazio ou e-mail inválido |
| Outbox inexistente | UUID não encontrado | HTTP 404, `OUTBOX_EVENT_NOT_FOUND` | `GET /api/outbox/00000000-0000-0000-0000-000000000000` |
| Payload inválido na Outbox | Desserialização falha | `FALHA_DEFINITIVA` na tabela | Cenário raro; ver `mensagemErro` na Outbox |
| Carga alta | Muitos cadastros | Backlog na Outbox e filas; processamento gradual | `POST /api/testes/carga/alunos?quantidade=30` |
| Banco indisponível | Falha JPA | HTTP 500, `DATABASE_ERROR` | Cenário extremo; `GET /api/diagnostico` → `database: DOWN` |

---

## 10. Tratamento de erros e diagnóstico

### Padronização

- **`ErrorCode`** — enum (`VALIDATION_ERROR`, `OUTBOX_EVENT_NOT_FOUND`, `RABBITMQ_PUBLISH_ERROR`, …).
- **`ApiErrorResponse`** — corpo JSON: `timestamp`, `status`, `error`, `errorCode`, `message`, `component`, `path`, `eventId`, `correlationId`, `details`.
- **`GlobalExceptionHandler`** — mapeia exceções para HTTP e `ApiErrorResponse`.

### Componentes de erro

| `component` | Origem típica |
|-------------|----------------|
| `API_VALIDATION` | Bean Validation no POST |
| `API` | Regras de negócio (ex.: e-mail duplicado → 409) |
| `DATABASE` | `DataAccessException` |
| `RABBITMQ` | Falha AMQP / broker |
| `OUTBOX` | Serialização, evento não encontrado |
| `CONSUMER` | Falha de processamento |

### Endpoint de diagnóstico

`GET /api/diagnostico` retorna, sem derrubar a aplicação:

- `api`, `database`, `rabbitmq` (UP/DOWN)
- `consumerAtivo`, `outboxBacklog`, `outboxFalhasTemporarias`
- `filaPrincipal`, `observacao`

### Exemplos resumidos

**Validação (400):**
```json
{
  "errorCode": "VALIDATION_ERROR",
  "component": "API_VALIDATION",
  "details": { "email": "Email inválido" }
}
```

**Outbox não encontrada (404):**
```json
{
  "errorCode": "OUTBOX_EVENT_NOT_FOUND",
  "component": "OUTBOX"
}
```

**RabbitMQ (publicação / diagnóstico):**
- Log: `[RABBITMQ][PUBLISH_ERROR]`
- Outbox: `FALHA_TEMPORARIA`, mensagem com “RabbitMQ indisponível ou falha de publicação”
- Diagnóstico: `rabbitmq: "DOWN"`

### Logs por prefixo

`[API]`, `[DATABASE]`, `[RABBITMQ]`, `[OUTBOX]`, `[CONSUMER]`, `[RETRY]`, `[DLQ]`, `[DIAGNOSTICO]`

---

## 11. Disponibilidade

| Falha | Comportamento |
|-------|----------------|
| Consumer cai ou é pausado | RabbitMQ **segura** mensagens na fila |
| RabbitMQ cai | **Outbox** segura eventos; API ainda pode cadastrar |
| RabbitMQ volta | OutboxPublisher **retoma** publicação |
| Processamento falha | **Retry** e depois **DLQ** |
| API ou banco cai | Novas requisições **não** são atendidas normalmente |

Em produção seriam necessários cluster RabbitMQ, banco persistente, múltiplas instâncias e health checks automatizados.

---

## 12. Escalabilidade

- A API **não executa** tarefas secundárias no fluxo principal.
- O **RabbitMQ** absorve picos (buffer de mensagens).
- A **Outbox** permite publicação **gradual** (`batch-size`, `fixed-delay-ms`).
- **Consumers** podem ser escalados horizontalmente (várias instâncias na mesma fila).
- **Paginação** evita listagens pesadas (`page`, `size`, máx. 100).
- **Teste de carga** (`POST /api/testes/carga/alunos`) demonstra backlog e esvaziamento eventual.

---

## 13. Flexibilidade e desacoplamento

- O **Service** não chama auditoria ou consumer diretamente.
- O **Controller** não invoca o consumer.
- O **OutboxPublisher** / **Producer** apenas publica o contrato `AlunoCadastradoEvent`.
- O **Consumer** reage ao evento na fila.
- Novos consumidores poderiam escutar o mesmo evento (outras filas/routing keys) sem alterar o cadastro.

---

## 14. Consistência eventual

| Momento | Estado visível |
|---------|----------------|
| Após POST 201 | Aluno + Outbox (`PENDENTE` ou em breve `PUBLICADO`) |
| Após publicação | Mensagem no RabbitMQ |
| Após consumer | Auditoria e tentativas no H2 |

O aluno existe **antes** da auditoria aparecer. Isso é **esperado** em arquitetura assíncrona: troca-se consistência imediata end-to-end por disponibilidade, desacoplamento e resiliência.

---

## 15. Rastreabilidade

- **`eventId`** — identificador único do evento (resposta do POST, Outbox, auditoria, tentativas).
- **`correlationId`** — correlação ponta a ponta.
- **Outbox** — `GET /api/outbox`, `/api/outbox/{eventId}`, `/api/outbox/status`.
- **Auditoria** — `GET /api/auditorias`.
- **Tentativas** — `GET /api/tentativas/{eventId}`.
- **Métricas** — `GET /api/eventos/status` (totais, tempos, backlog Outbox).
- **Diagnóstico** — `GET /api/diagnostico`.
- **Logs** — prefixos por componente.

---

## 16. Comportamento sob carga

- `POST /api/testes/carga/alunos?quantidade=N` (default 10, **máximo 100**).
- Cada cadastro usa o fluxo real: aluno + Outbox na mesma transação.
- Eventos podem **acumular** na Outbox (`outboxBacklog` em `/api/eventos/status`).
- O publisher envia em **lotes**; RabbitMQ e consumer processam **gradualmente**.
- Demonstra latência eventual sob pico, sem perder eventos no cadastro.

---

## 17. Relação com requisitos do trabalho

| Requisito | Como foi atendido | Evidência |
|-----------|-------------------|-----------|
| Ação principal via API | `POST /api/alunos` | HTTP 201, aluno no H2 |
| Publicação de evento | Outbox + `AlunoEventProducer` | Logs `[RABBITMQ]`, Outbox `PUBLICADO` |
| Broker / mensageria | RabbitMQ, exchange, filas | Painel :15672, `DOCUMENTACAO` §5 |
| Armazenamento temporário | Filas duráveis | Mensagens Ready com consumer pausado |
| Consumo assíncrono | `@RabbitListener` | Resposta 201 antes do `[CONSUMER]` |
| Tarefa em segundo plano | `Thread.sleep(1000)` + auditoria | Logs do consumer |
| Desacoplamento | Sem chamada API → consumer | Apenas fila + evento |
| Consumer indisponível | Pausar listener | `/api/consumer/pausar`, fila acumula |
| Retry / reprocessamento | Outbox + fila retry consumer | `/api/tentativas/{eventId}` |
| DLQ | `fila.aluno-cadastrado.dlq` | `forcarErro=true` após 3 tentativas |
| Tempo publicação → processamento | `tempoProcessamentoMs` | Auditoria, `/api/eventos/status` |
| Consistência eventual | Aluno antes da auditoria | Comparar endpoints |
| Falhas | Validação, simulação, broker fora | §9, Postman pasta Diagnóstico |
| Disponibilidade | Outbox + filas + pausa consumer | `/api/diagnostico` |
| Escalabilidade | Fluxo desacoplado, batch Outbox | Teste de carga, §12 |
| Rastreabilidade | IDs + histórico | `eventId`, `/api/tentativas` |

---

## 18. Limitações da versão didática

- **H2 em memória** — dados perdidos ao reiniciar a aplicação.
- **Instância única** da API — sem balanceador de carga.
- **RabbitMQ local** — sem cluster de alta disponibilidade.
- **Sem autenticação** — endpoints administrativos abertos.
- **Endpoint de carga** — apenas para demonstração acadêmica.
- **Sem rate limiting** real nem filas prioritárias avançadas.
- **Sem Prometheus/Grafana** — métricas via REST e logs.

**Em produção:** PostgreSQL (ou outro banco persistente), autenticação/autorização, múltiplas instâncias da API e do consumer, cluster RabbitMQ, monitoramento, idempotência reforçada no consumer e relay Outbox dedicado se necessário.

---

## Referência rápida — filas e configuração

| Recurso | Nome |
|---------|------|
| Exchange | `academico.events` |
| Routing key | `aluno.cadastrado` |
| Fila principal | `fila.aluno-cadastrado` |
| Fila retry | `fila.aluno-cadastrado.retry` |
| DLQ | `fila.aluno-cadastrado.dlq` |
| Max tentativas consumer | 3 |
| Retry TTL | 5s |
| Outbox delay | 3000 ms |
| Outbox batch | 10 |
