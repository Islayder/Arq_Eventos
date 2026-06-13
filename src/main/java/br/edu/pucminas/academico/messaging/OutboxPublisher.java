package br.edu.pucminas.academico.messaging;

import br.edu.pucminas.academico.config.OutboxProperties;
import br.edu.pucminas.academico.event.AlunoCadastradoEvent;
import br.edu.pucminas.academico.exception.RabbitMqPublishException;
import br.edu.pucminas.academico.model.OutboxEvent;
import br.edu.pucminas.academico.model.StatusOutboxEvent;
import br.edu.pucminas.academico.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxEventRepository outboxEventRepository;
    private final AlunoEventProducer eventProducer;
    private final ObjectMapper objectMapper;
    private final OutboxProperties outboxProperties;

    public OutboxPublisher(OutboxEventRepository outboxEventRepository,
                           AlunoEventProducer eventProducer,
                           ObjectMapper objectMapper,
                           OutboxProperties outboxProperties) {
        this.outboxEventRepository = outboxEventRepository;
        this.eventProducer = eventProducer;
        this.objectMapper = objectMapper;
        this.outboxProperties = outboxProperties;
    }

    @Scheduled(fixedDelayString = "${academico.outbox.fixed-delay-ms:3000}")
    @Transactional
    public void publicarEventosPendentes() {
        log.debug("[OUTBOX] Buscando eventos pendentes para publicação");

        int batchSize = Math.max(1, outboxProperties.getBatchSize());
        List<OutboxEvent> pendentes = outboxEventRepository.findByStatusInOrderByCriadoEmAsc(
                List.of(StatusOutboxEvent.PENDENTE, StatusOutboxEvent.FALHA_TEMPORARIA),
                PageRequest.of(0, batchSize)).getContent();

        if (pendentes.isEmpty()) {
            return;
        }

        log.info("[OUTBOX] Buscando eventos pendentes para publicação | quantidade={}", pendentes.size());

        for (OutboxEvent outbox : pendentes) {
            publicarEvento(outbox);
        }
    }

    private void publicarEvento(OutboxEvent outbox) {
        try {
            AlunoCadastradoEvent evento = objectMapper.readValue(outbox.getPayload(), AlunoCadastradoEvent.class);

            log.info("[OUTBOX] Publicando evento eventId={} | routingKey={}",
                    outbox.getEventId(), outbox.getRoutingKey());

            eventProducer.publicarAlunoCadastrado(evento);

            LocalDateTime agora = LocalDateTime.now();
            outbox.setStatus(StatusOutboxEvent.PUBLICADO);
            outbox.setPublicadoEm(agora);
            outbox.setUltimaTentativaEm(agora);
            outbox.setMensagemErro(null);
            outboxEventRepository.save(outbox);

            log.info("[OUTBOX] Evento publicado com sucesso eventId={}", outbox.getEventId());
        } catch (JsonProcessingException e) {
            String mensagemErro = "Payload inválido ou corrupto: " + e.getOriginalMessage();
            marcarFalhaDefinitiva(outbox, mensagemErro);
            log.error("[OUTBOX][DESERIALIZATION_ERROR] Payload inválido eventId={} | erro={}",
                    outbox.getEventId(), e.getMessage());
        } catch (RabbitMqPublishException e) {
            tratarFalhaRabbitMq(outbox, e.getMessage());
        } catch (AmqpException e) {
            tratarFalhaRabbitMq(outbox, e.getMessage());
        } catch (Exception e) {
            if (isFalhaRabbitMq(e)) {
                tratarFalhaRabbitMq(outbox, e.getMessage());
            } else {
                marcarFalhaTemporaria(outbox, "Falha inesperada na publicação: " + e.getMessage());
                log.warn("[OUTBOX] Falha temporária ao publicar eventId={} | tentativas={} | erro={}",
                        outbox.getEventId(), outbox.getTentativasPublicacao(), e.getMessage());
            }
        }
    }

    private void tratarFalhaRabbitMq(OutboxEvent outbox, String mensagemOriginal) {
        String mensagemErro = "RabbitMQ indisponível ou falha de publicação: " + mensagemOriginal;
        marcarFalhaTemporaria(outbox, mensagemErro);
        log.warn("[OUTBOX][RABBITMQ_UNAVAILABLE] Evento mantido na Outbox eventId={} tentativas={}",
                outbox.getEventId(), outbox.getTentativasPublicacao());
    }

    private boolean isFalhaRabbitMq(Throwable e) {
        Throwable atual = e;
        while (atual != null) {
            if (atual instanceof AmqpException || atual instanceof RabbitMqPublishException) {
                return true;
            }
            atual = atual.getCause();
        }
        return false;
    }

    private void marcarFalhaTemporaria(OutboxEvent outbox, String erro) {
        outbox.setStatus(StatusOutboxEvent.FALHA_TEMPORARIA);
        outbox.setTentativasPublicacao(outbox.getTentativasPublicacao() + 1);
        outbox.setUltimaTentativaEm(LocalDateTime.now());
        outbox.setMensagemErro(erro);
        outboxEventRepository.save(outbox);
    }

    private void marcarFalhaDefinitiva(OutboxEvent outbox, String erro) {
        outbox.setStatus(StatusOutboxEvent.FALHA_DEFINITIVA);
        outbox.setUltimaTentativaEm(LocalDateTime.now());
        outbox.setMensagemErro(erro);
        outboxEventRepository.save(outbox);
    }
}
