# Guia de Apresentação — Plataforma Acadêmica Assíncrona

Roteiro prático para apresentação universitária de **aproximadamente 20 minutos**.

**Collection Postman:** `docs/postman_collection_plataforma_academica_assincrona.json`  
**Detalhes técnicos:** [DOCUMENTACAO_TECNICA.md](DOCUMENTACAO_TECNICA.md)

---

## 1. Objetivo da apresentação

Demonstrar como uma API de cadastro acadêmico usa **mensageria assíncrona**, **Transactional Outbox**, **retry**, **DLQ** e **rastreabilidade** para separar a ação principal (cadastro rápido) do processamento secundário (auditoria, tentativas, métricas), com resiliência quando o consumer ou o RabbitMQ ficam indisponíveis.

---

## 2. Preparação antes da apresentação

- [ ] RabbitMQ rodando (serviço `RabbitMQ` no Windows ou equivalente)
- [ ] Painel http://localhost:15672 aberto (guest / guest)
- [ ] `.\mvnw.cmd spring-boot:run` — API em http://localhost:8080
- [ ] Postman: collection importada; variáveis `baseUrl`, `eventId` e `correlationId` (padrão já na collection)
- [ ] Terminal da aplicação visível (logs `[RABBITMQ]`, `[OUTBOX]`, `[CONSUMER]`, `[RETRY]`, `[DLQ]`)
- [ ] Código aberto nos arquivos da §6 (opcional, para perguntas)
- [ ] Diagrama de arquitetura aberto: `docs/diagramas/arquitetura-geral.png`

---

## 3. Roteiro de 20 minutos

| Tempo | Tópico | O que fazer |
|-------|--------|-------------|
| **0–2 min** | Contexto e problema | Problema: cadastro rápido vs. tarefas lentas; stack Java, Spring, RabbitMQ, H2 |
| **2–5 min** | Arquitetura | Diagrama POST → H2 → Outbox → RabbitMQ → Consumer; painel RabbitMQ (filas) |
| **5–8 min** | Fluxo normal | Pasta **01** — POST aluno, outbox PUBLICADO, auditorias |
| **8–11 min** | Consumer indisponível | Pasta **02** — pausar, 2 cadastros, fila RabbitMQ, retomar |
| **11–14 min** | RabbitMQ fora + Outbox | Pasta **03** — parar broker, cadastro, religar, consultas finais |
| **14–16 min** | Retry e DLQ | Pasta **04** — `forcarErro=true`, aguardar ~25–30s, tentativas, DLQ |
| **16–17 min** | Carga / backlog | Pasta **05** — carga 30, outbox/status, eventos/status |
| **17–18 min** | Diagnóstico e erros | Pasta **06** — 400 validação, 404 outbox |
| **18–20 min** | Conclusão | Trade-offs: consistência eventual vs. disponibilidade; evoluções em produção |

---

## 4. Ordem recomendada no Postman

### Lista numerada (roteiro da apresentação)

1. `GET /api/health`
2. `GET /api/diagnostico`
3. `POST /api/alunos` — cadastro normal (`forcarErro: false`)
4. `GET /api/outbox/status`
5. `GET /api/auditorias?page=0&size=20`
6. `GET /api/eventos/status`
7. `POST /api/consumer/pausar`
8. `POST /api/alunos` — duas vezes (e-mails únicos; pasta **02**)
9. Mostrar fila `fila.aluno-cadastrado` no RabbitMQ Management
10. `POST /api/consumer/retomar`
11. `GET /api/auditorias?page=0&size=20`
12. **Parar** o serviço RabbitMQ
13. `GET /api/diagnostico`
14. `POST /api/alunos` — cadastro válido (RabbitMQ fora)
15. `GET /api/outbox/status`
16. **Religar** RabbitMQ; aguardar scheduler (~15–30s se houver eventos pendentes)
17. `GET /api/outbox/status`
18. `POST /api/alunos` — `forcarErro: true` (`eventId` atualizado automaticamente na collection)
19. Aguardar cerca de **25–30s** → `GET /api/tentativas/{{eventId}}`
20. `POST /api/testes/carga/alunos?quantidade=30`
21. `GET /api/eventos/status`

Opcional (pasta **06**): `POST` validação inválida (400), `GET` outbox inexistente (404).

### Detalhamento por pasta da collection

Execute as pastas **na sequência numérica** (cada pasta contém as requests na ordem correta).

### 00 - Preparação

`GET /api/health` → `GET /api/diagnostico` → `GET /api/consumer/status` → `GET /api/eventos/status` → `GET /api/outbox/status`

### 01 - Fluxo normal

`POST` cadastro normal → aguardar ~3–5s → `GET /api/outbox/status` → `GET /api/auditorias` → `GET /api/tentativas` → `GET /api/eventos/status`

O POST grava `eventId` na variável da collection automaticamente.

### 02 - Consumer indisponível

`POST /api/consumer/pausar` → status → 2× `POST /api/alunos` → **mostrar fila** `fila.aluno-cadastrado` no RabbitMQ (Ready > 0) → `GET /api/auditorias` (sem novos) → `POST /api/consumer/retomar` → `GET /api/auditorias` → `GET /api/eventos/status`

### 03 - RabbitMQ indisponível e Outbox

1. **Parar** o serviço RabbitMQ (Windows Services).
2. Executar requests da pasta até `GET Outbox por EventId` (sem auditoria do evento ainda).
3. **Iniciar** RabbitMQ; aguardar scheduler (~**15–30s** se houver eventos pendentes).
4. Executar as requests **“Após religar RabbitMQ”** (`outbox/status`, `auditorias`, `tentativas/{{eventId}}`).

Leia a descrição da pasta na collection antes de começar.

### 04 - Retry e DLQ

`POST` com `forcarErro: true` → aguardar cerca de **25–30s** → `GET /api/tentativas` → `GET /api/tentativas/{{eventId}}` → auditorias, métricas, outbox.

### 05 - Carga e backlog

`POST /api/testes/carga/alunos?quantidade=30` → repetir consultas de status/outbox/auditorias (processamento gradual).

### 06 - Diagnóstico e erros

`GET /api/diagnostico` → `POST` body inválido (400) → `GET` outbox UUID inexistente (404).

### 08 - Consultas gerais

Subpastas **Alunos**, **Consumer**, **Outbox**, **Auditorias**, **Tentativas**, **Métricas**, **Diagnóstico** — uso avulso fora do roteiro.

**Variáveis:** `baseUrl` = `http://localhost:8080` | `eventId` e `correlationId` = preenchidos automaticamente nos POST das pastas 01, 03 e 04.

---

## 5. O que mostrar no RabbitMQ

Painel: http://localhost:15672 → aba **Queues and Streams**

| Fila | O que observar |
|------|----------------|
| `fila.aluno-cadastrado` | Mensagens **Ready** com consumer pausado; **consumidas** após retomar |
| `fila.aluno-cadastrado.retry` | Mensagens em retry (TTL 5s) após `forcarErro=true` |
| `fila.aluno-cadastrado.dlq` | Mensagem após esgotar 3 tentativas |

Destaque: o broker **armazena** mensagens; a API **não** espera o consumer para responder ao usuário.

---

## 6. O que mostrar no código

| Arquivo | O que prova |
|---------|-------------|
| `AlunoController` | Entrada HTTP; não chama consumer |
| `AlunoService` | Cadastro + `outboxEventService.salvarEventoAlunoCadastrado` na mesma transação |
| `OutboxEvent` | Entidade Outbox; status, payload, tentativas |
| `OutboxPublisher` | Scheduler; publica pendentes; trata falha RabbitMQ / payload |
| `RabbitMQConfig` | Exchange, filas, retry, DLQ, listener id |
| `AlunoEventProducer` | Publicação AMQP; `RabbitMqPublishException` |
| `AlunoCadastradoConsumer` | `@RabbitListener`; retry/DLQ; `forcarErro` |
| `GlobalExceptionHandler` | `ApiErrorResponse` padronizado |
| `DiagnosticoController` / `DiagnosticoService` | Saúde operacional sem derrubar a API |

---

## 7. Falas sugeridas

**Abertura:** “Vamos mostrar como separar o cadastro rápido do processamento em background usando eventos, Outbox e RabbitMQ.”

**Arquitetura:** “O usuário recebe 201 quando o aluno e o evento estão no banco. O RabbitMQ e o consumer trabalham depois, de forma assíncrona.”

**Fluxo normal:** “A API já respondeu; a auditoria aparece segundos depois — isso é consistência eventual.”

**Consumer pausado:** “Pausamos só o listener. O broker guardou as mensagens; ao retomar, o backlog foi processado.”

**RabbitMQ fora:** “Com Outbox, o evento não se perde: fica no H2 e publica quando o broker volta.”

**Retry/DLQ:** “Falha no processamento não derruba o cadastro. Retry tenta de novo; DLQ isola o que não deu certo.”

**Carga:** “Muitos cadastros enfileiram na Outbox e no RabbitMQ; o processamento é gradual.”

**Diagnóstico:** “Um endpoint mostra se o problema é API, banco ou broker — sem adivinhar pelo log.”

**Conclusão:** “Ganhamos desacoplamento e resiliência; pagamos com consistência eventual e mais peças para operar.”

---

## 8. Perguntas prováveis e respostas

**O RabbitMQ responde o usuário?**  
Não. Quem responde HTTP é o Controller após salvar aluno e Outbox. O RabbitMQ só transporta mensagens.

**Quem salva o aluno?**  
O `AlunoService` + `Repository` no H2, na mesma transação do Outbox.

**Quem chama o Consumer?**  
O Spring AMQP, quando há mensagem na fila. O Controller não chama o consumer.

**Por que usar RabbitMQ?**  
Requisito do trabalho; broker maduro para filas, roteamento, retry e DLQ.

**Por que usar Outbox?**  
Para não perder o evento se o broker cair no momento da publicação.

**Por que não publicar direto no RabbitMQ no cadastro?**  
Risco de aluno salvo sem mensagem no broker. Outbox garante persistência local primeiro.

**O que acontece se o Consumer cair?**  
Mensagens ficam na fila. Ao retomar o listener (`/api/consumer/retomar`), o backlog é consumido.

**O que acontece se o RabbitMQ cair?**  
Outbox mantém `PENDENTE`/`FALHA_TEMPORARIA`; republica quando o broker volta. `GET /api/diagnostico` mostra `rabbitmq: DOWN`.

**O que acontece se o banco cair?**  
Novos cadastros falham; diagnóstico pode mostrar `database: DOWN`.

**Qual é a política de retry?**  
Duas camadas: **Outbox** (republicação ao broker) e **Consumer** (até 3 tentativas, TTL 5s, depois DLQ).

**O retry é infinito?**  
Na Outbox, tentativas continuam enquanto o broker estiver fora (didático). No consumer, há limite (3) e depois DLQ.

**Para que serve a DLQ?**  
Isolar mensagens que falharam definitivamente no processamento, sem travar a fila principal.

**Como melhora a escalabilidade?**  
API responde rápido; broker e consumers absorvem picos; dá para escalar consumers horizontalmente.

**Como aumenta a flexibilidade?**  
Contrato por evento (`AlunoCadastradoEvent`); novos consumidores podem ser adicionados sem mudar o cadastro.

**Como reduz o acoplamento?**  
API não conhece implementação do consumer; integração só via mensagem e fila.

**O sistema é imediatamente consistente?**  
Não entre cadastro e auditoria. O aluno existe após o POST; auditoria chega depois.

**Como sabem de onde veio o erro?**  
`ApiErrorResponse` com `errorCode` e `component`; logs com prefixo; `/api/diagnostico` e Outbox.

**O que acontece com muitas requisições?**  
API tende a responder enquanto o H2 suportar; eventos acumulam na Outbox/RabbitMQ e processam depois.

**O que mudaria em produção?**  
PostgreSQL, autenticação, cluster RabbitMQ, microsserviços, monitoramento (Prometheus), idempotência reforçada.

---

## 9. Plano B

| Problema | Alternativa |
|----------|-------------|
| RabbitMQ não abre | Mostrar `GET /api/diagnostico` com `rabbitmq: DOWN` e Outbox com `FALHA_TEMPORARIA`; explicar teoricamente o fluxo com slides/diagrama em [DOCUMENTACAO_TECNICA.md](DOCUMENTACAO_TECNICA.md) |
| API não sobe | Verificar porta 8080 ocupada; `.\mvnw.cmd clean install`; RabbitMQ não precisa impedir o start |
| Postman com erro | Reexecutar o roteiro da §4 deste guia; endpoints resumidos em [README.md](README.md) § Endpoints principais |
| Consumer não processa | Verificar `GET /api/consumer/status`; `POST /api/consumer/retomar` |
| Fila não acumula | Confirmar consumer pausado **antes** dos POSTs; refresh no painel RabbitMQ |
| Outbox não publica | RabbitMQ ligado? Aguardar 3s+ entre ciclos; `GET /api/outbox/status` |
| Diagnóstico tudo DOWN | Banco: app subiu? RabbitMQ: serviço Windows |
| Porta 8080 ocupada | `Get-NetTCPConnection -LocalPort 8080` e encerrar processo ou mudar `server.port` |

---

## Checklist rápido de requisitos (banca)

| Item | Demonstração mínima |
|------|---------------------|
| API + evento + broker + consumo assíncrono | Pasta **01** + logs + fila RabbitMQ |
| Consumer pausável | Pasta **02** |
| Outbox | Pasta **03** |
| Retry + DLQ | Pasta **04** |
| Rastreabilidade | `eventId`, pastas **01** e **04** |
| Erros padronizados | Pasta **06** |
| Carga | Pasta **05** |
