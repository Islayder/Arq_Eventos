# Plataforma Academica Assincrona

Trabalho de **Arquitetura de Software** - Arquitetura Orientada a Eventos e Mensageria.

## Resumo

A aplicacao simula o cadastro de alunos em uma plataforma academica. A acao principal salva o aluno e registra um evento na **Transactional Outbox** na mesma transacao do H2. Um publicador assincrono (`OutboxPublisher`) envia o evento ao **RabbitMQ**, e um **Consumer** processa em segundo plano auditoria, historico de tentativas, metricas, retry e DLQ, sem bloquear a resposta HTTP do cadastro.

## Tecnologias

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring AMQP
- RabbitMQ
- H2 Database
- Maven
- Insomnia

## Arquitetura resumida

```text
POST /api/alunos
  -> Controller
  -> Service
  -> Repository
  -> H2
  -> OutboxEvent
  -> resposta 201
  -> OutboxPublisher
  -> RabbitMQ
  -> Consumer
  -> Auditoria / Tentativas / Metricas
```

- O **Controller** responde a acao principal, que e o cadastro do aluno.
- O **RabbitMQ** nao responde o usuario; ele armazena e entrega mensagens.
- O **Consumer** executa tarefas secundarias de forma assincrona, acionado pelo Spring AMQP quando ha mensagem na fila.

Detalhes em [DOCUMENTACAO_TECNICA.md](DOCUMENTACAO_TECNICA.md).

## Diagrama de arquitetura

O diagrama mostra a separacao entre o fluxo principal da API, a Transactional Outbox, o RabbitMQ e o Consumer assincrono.

- **Principal:** [docs/diagramas/arquitetura-geral.png](docs/diagramas/arquitetura-geral.png)
- **Opcional:** [docs/diagramas/Arquitetura_Fluxo.png](docs/diagramas/Arquitetura_Fluxo.png)

## Como rodar

### Pre-requisitos

1. **RabbitMQ** em execucao.
2. Painel de gerenciamento: http://localhost:15672
3. Usuario padrao: `guest`
4. Senha padrao: `guest`
5. **Insomnia** para executar as chamadas HTTP da demonstracao.

### Build e execucao

```bash
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

- API: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console
- JDBC: `jdbc:h2:mem:academico`
- Usuario H2: `sa`
- Senha H2: vazia

## Demonstracao com Insomnia e RabbitMQ

Importe no Insomnia a collection [docs/collections_plataforma_academica_assincrona.json](docs/collections_plataforma_academica_assincrona.json). Use o painel do RabbitMQ para mostrar as filas recebendo, acumulando e entregando mensagens.

Roteiro sugerido:

| Etapa | Objetivo | Como demonstrar |
|-------|----------|-----------------|
| 1 | Verificar saude inicial | `GET /api/health`, `GET /api/diagnostico` |
| 2 | Fluxo normal | `POST /api/alunos`, depois consultar outbox, auditorias e tentativas |
| 3 | Mensagem na fila | Abrir RabbitMQ Management em `http://localhost:15672` e verificar `fila.aluno-cadastrado` |
| 4 | Consumer indisponivel | `POST /api/consumer/pausar`, cadastrar alunos, observar mensagens acumulando, depois `POST /api/consumer/retomar` |
| 5 | Retry e DLQ | Cadastrar aluno com `"forcarErro": true` e acompanhar tentativas ate a DLQ |
| 6 | RabbitMQ indisponivel | Parar o RabbitMQ, cadastrar aluno, verificar Outbox com falha temporaria, religar RabbitMQ e observar republicacao |
| 7 | Carga e backlog | `POST /api/testes/carga/alunos?quantidade=30`, acompanhar backlog e processamento gradual |

Exemplo de cadastro normal:

```json
{
  "nome": "Joao Silva",
  "email": "joao.silva.demo@demo.local",
  "forcarErro": false
}
```

Exemplo para demonstrar retry e DLQ:

```json
{
  "nome": "Aluno Com Erro",
  "email": "aluno.erro.demo@demo.local",
  "forcarErro": true
}
```

## Endpoints principais

| Grupo | Metodo | Endpoint |
|-------|--------|----------|
| **Health / Diagnostico** | GET | `/api/health`, `/api/diagnostico` |
| **Alunos** | POST, GET | `/api/alunos`, `/api/alunos?page=&size=` |
| **Consumer** | GET, POST | `/api/consumer/status`, `/api/consumer/pausar`, `/api/consumer/retomar` |
| **Outbox** | GET | `/api/outbox`, `/api/outbox/status`, `/api/outbox/{eventId}` |
| **Auditorias** | GET | `/api/auditorias?page=&size=` |
| **Tentativas** | GET | `/api/tentativas`, `/api/tentativas/{eventId}` |
| **Metricas** | GET | `/api/eventos/status` |
| **Testes de carga** | POST | `/api/testes/carga/alunos?quantidade=` |

Parametros de paginacao nas listagens:

- `page`: default `0`
- `size`: default `20`, maximo `100`

## Documentos e artefatos

| Artefato | Conteudo |
|----------|----------|
| [DOCUMENTACAO_TECNICA.md](DOCUMENTACAO_TECNICA.md) | Arquitetura, fluxos, Outbox, retry, DLQ, falhas, disponibilidade e requisitos |
| [docs/collections_plataforma_academica_assincrona.json](docs/collections_plataforma_academica_assincrona.json) | Collection de requisicoes para importar no Insomnia |
| [docs/diagramas/arquitetura-geral.png](docs/diagramas/arquitetura-geral.png) | Diagrama principal da arquitetura |
| [docs/diagramas/Arquitetura_Fluxo.png](docs/diagramas/Arquitetura_Fluxo.png) | Diagrama simplificado do fluxo |

## Entrega

- Codigo-fonte e `pom.xml`
- `README.md`
- `DOCUMENTACAO_TECNICA.md`
- Collection em `docs/collections_plataforma_academica_assincrona.json`
- Diagramas em `docs/diagramas`
