package br.edu.pucminas.academico.service;

import br.edu.pucminas.academico.config.RabbitMQConfig;
import br.edu.pucminas.academico.dto.EventoStatusResponse;
import br.edu.pucminas.academico.model.StatusAuditoriaEvento;
import br.edu.pucminas.academico.model.StatusOutboxEvent;
import br.edu.pucminas.academico.repository.AuditoriaEventoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventoStatusService {

    private final AuditoriaEventoRepository auditoriaRepository;
    private final ConsumerControlService consumerControlService;
    private final TentativaProcessamentoService tentativaProcessamentoService;
    private final OutboxEventService outboxEventService;

    public EventoStatusService(AuditoriaEventoRepository auditoriaRepository,
                               ConsumerControlService consumerControlService,
                               TentativaProcessamentoService tentativaProcessamentoService,
                               OutboxEventService outboxEventService) {
        this.auditoriaRepository = auditoriaRepository;
        this.consumerControlService = consumerControlService;
        this.tentativaProcessamentoService = tentativaProcessamentoService;
        this.outboxEventService = outboxEventService;
    }

    @Transactional(readOnly = true)
    public EventoStatusResponse obterResumo() {
        StatusAuditoriaEvento processado = StatusAuditoriaEvento.PROCESSADO;

        EventoStatusResponse response = new EventoStatusResponse();
        response.setTotalEventosAuditados(auditoriaRepository.count());
        response.setTotalSucesso(auditoriaRepository.countByStatus(StatusAuditoriaEvento.PROCESSADO));
        response.setTotalFalha(auditoriaRepository.countByStatus(StatusAuditoriaEvento.FALHA_REPROCESSADA));
        response.setTotalDlq(auditoriaRepository.countByStatus(StatusAuditoriaEvento.ENVIADO_PARA_DLQ));
        response.setTempoMedioProcessamentoMs(
                auditoriaRepository.findTempoMedioProcessamento(processado));
        response.setMenorTempoProcessamentoMs(
                auditoriaRepository.findMenorTempoProcessamento(processado));
        response.setMaiorTempoProcessamentoMs(
                auditoriaRepository.findMaiorTempoProcessamento(processado));
        response.setTotalTentativasRegistradas(tentativaProcessamentoService.contarTotalRegistradas());
        response.setTotalRetriesRegistrados(tentativaProcessamentoService.contarRetriesRegistrados());
        response.setTotalOutbox(outboxEventService.contarTotal());
        response.setOutboxPendentes(outboxEventService.contarPorStatus(StatusOutboxEvent.PENDENTE));
        response.setOutboxPublicados(outboxEventService.contarPorStatus(StatusOutboxEvent.PUBLICADO));
        response.setOutboxFalhasTemporarias(outboxEventService.contarPorStatus(StatusOutboxEvent.FALHA_TEMPORARIA));
        response.setOutboxFalhasDefinitivas(outboxEventService.contarPorStatus(StatusOutboxEvent.FALHA_DEFINITIVA));
        response.setOutboxBacklog(outboxEventService.contarBacklog());

        long totalOutbox = response.getTotalOutbox();
        long publicados = response.getOutboxPublicados();
        if (totalOutbox > 0) {
            response.setPercentualOutboxPublicado(Math.round(publicados * 10000.0 / totalOutbox) / 100.0);
        } else {
            response.setPercentualOutboxPublicado(0.0);
        }

        response.setObservacaoDisponibilidade(
                "A API salva alunos e registra eventos na Outbox; o processamento secundário pode atrasar se houver backlog.");
        response.setConsumerAtivo(consumerControlService.isRunning());
        response.setListenerId(RabbitMQConfig.LISTENER_ALUNO_CADASTRADO);
        return response;
    }
}
