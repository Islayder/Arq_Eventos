# Validação Final — Plataforma Acadêmica Assíncrona

Evidência de fechamento do trabalho (build + cenários Postman).

## Build

| Item | Resultado |
|------|-----------|
| `.\mvnw.cmd clean install` | **OK** — compilação e `AcademicoApplicationTests` sem falhas |

## Testes de cenário (Postman)

Executados com RabbitMQ ativo, API em `http://localhost:8080`, collection em `docs/postman_collection_plataforma_academica_assincrona.json`, pastas **00–06** na ordem numérica.

| # | Cenário | Pasta | Resultado |
|---|---------|-------|-----------|
| 1 | Preparação — health, diagnóstico, status inicial | **00** | OK |
| 2 | Fluxo normal — cadastro, outbox PUBLICADO, auditoria | **01** | OK |
| 3 | Consumer indisponível — fila acumula, retomar processa backlog | **02** | OK |
| 4 | RabbitMQ indisponível + Outbox — evento preservado, republicação | **03** | OK |
| 5 | Retry e DLQ — `forcarErro=true`, tentativas, DLQ | **04** | OK |
| 6 | Carga e backlog — 30 cadastros, processamento gradual | **05** | OK |
| 7 | Diagnóstico e erros — 400 validação, 404 outbox | **06** | OK |

## Ajustes após revisão

- Diagrama canônico em `docs/diagramas/arquitetura-geral.png`; referências unificadas nos documentos principais.
- Collection Postman em `docs/`; README e GUIA atualizados.
- `VALIDACAO_FINAL.md` recriado; removidas instruções obsoletas de export Eraser.
- `Arquitetura_Fluxo.png` mantido como visão simplificada opcional.

## Observações

- Pasta **03** exige parar/iniciar o serviço RabbitMQ manualmente no Windows.
- Pasta **04** requer aguardar ~25–30s para completar retry e DLQ.
