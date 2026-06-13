package br.edu.pucminas.academico.service;

import br.edu.pucminas.academico.config.RabbitMQConfig;
import br.edu.pucminas.academico.dto.OutboxEventResponse;
import br.edu.pucminas.academico.dto.OutboxStatusResponse;
import br.edu.pucminas.academico.dto.PagedResponse;
import br.edu.pucminas.academico.util.PaginationSupport;
import br.edu.pucminas.academico.event.AlunoCadastradoEvent;
import br.edu.pucminas.academico.exception.OutboxEventNotFoundException;
import br.edu.pucminas.academico.exception.OutboxSerializationException;
import br.edu.pucminas.academico.model.OutboxEvent;
import br.edu.pucminas.academico.model.StatusOutboxEvent;
import br.edu.pucminas.academico.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class OutboxEventService {

    private static final String TIPO_EVENTO_ALUNO = "AlunoCadastradoEvent";
    private static final String AGGREGATE_TYPE_ALUNO = "Aluno";

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OutboxEventService(OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OutboxEvent salvarEventoAlunoCadastrado(AlunoCadastradoEvent evento) {
        try {
            String payload = objectMapper.writeValueAsString(evento);

            OutboxEvent outbox = new OutboxEvent();
            outbox.setEventId(evento.getEventId());
            outbox.setCorrelationId(evento.getCorrelationId());
            outbox.setTipoEvento(TIPO_EVENTO_ALUNO);
            outbox.setAggregateType(AGGREGATE_TYPE_ALUNO);
            outbox.setAggregateId(evento.getAlunoId());
            outbox.setRoutingKey(RabbitMQConfig.ROUTING_KEY_ALUNO_CADASTRADO);
            outbox.setPayload(payload);
            outbox.setStatus(StatusOutboxEvent.PENDENTE);
            outbox.setTentativasPublicacao(0);
            outbox.setCriadoEm(LocalDateTime.now());

            return outboxEventRepository.save(outbox);
        } catch (JsonProcessingException e) {
            throw new OutboxSerializationException(evento.getEventId(), evento.getCorrelationId(), e);
        }
    }

    @Transactional(readOnly = true)
    public PagedResponse<OutboxEventResponse> listarPaginado(int page, int size) {
        Pageable pageable = PaginationSupport.toPageable(page, size);
        return PaginationSupport.toPagedResponse(
                outboxEventRepository.findAllByOrderByCriadoEmDesc(pageable),
                this::toResponse);
    }

    @Transactional(readOnly = true)
    public Optional<OutboxEventResponse> buscarPorEventId(UUID eventId) {
        return outboxEventRepository.findByEventId(eventId).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public OutboxEventResponse buscarPorEventIdOuLancar(UUID eventId) {
        return buscarPorEventId(eventId)
                .orElseThrow(() -> new OutboxEventNotFoundException(eventId));
    }

    @Transactional(readOnly = true)
    public OutboxStatusResponse obterStatusResumo() {
        OutboxStatusResponse response = new OutboxStatusResponse();
        response.setTotal(outboxEventRepository.count());
        response.setPendentes(outboxEventRepository.countByStatus(StatusOutboxEvent.PENDENTE));
        response.setPublicados(outboxEventRepository.countByStatus(StatusOutboxEvent.PUBLICADO));
        response.setFalhasTemporarias(outboxEventRepository.countByStatus(StatusOutboxEvent.FALHA_TEMPORARIA));
        response.setFalhasDefinitivas(outboxEventRepository.countByStatus(StatusOutboxEvent.FALHA_DEFINITIVA));
        return response;
    }

    public long contarTotal() {
        return outboxEventRepository.count();
    }

    public long contarPorStatus(StatusOutboxEvent status) {
        return outboxEventRepository.countByStatus(status);
    }

    public long contarBacklog() {
        return contarPorStatus(StatusOutboxEvent.PENDENTE)
                + contarPorStatus(StatusOutboxEvent.FALHA_TEMPORARIA);
    }

    private OutboxEventResponse toResponse(OutboxEvent outbox) {
        OutboxEventResponse response = new OutboxEventResponse();
        response.setId(outbox.getId());
        response.setEventId(outbox.getEventId());
        response.setCorrelationId(outbox.getCorrelationId());
        response.setTipoEvento(outbox.getTipoEvento());
        response.setAggregateType(outbox.getAggregateType());
        response.setAggregateId(outbox.getAggregateId());
        response.setRoutingKey(outbox.getRoutingKey());
        response.setStatus(outbox.getStatus().name());
        response.setTentativasPublicacao(outbox.getTentativasPublicacao());
        response.setCriadoEm(outbox.getCriadoEm());
        response.setUltimaTentativaEm(outbox.getUltimaTentativaEm());
        response.setPublicadoEm(outbox.getPublicadoEm());
        response.setMensagemErro(outbox.getMensagemErro());
        return response;
    }
}
