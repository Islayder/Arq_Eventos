package br.edu.pucminas.academico.messaging;

import br.edu.pucminas.academico.config.RabbitMQConfig;
import br.edu.pucminas.academico.event.AlunoCadastradoEvent;
import br.edu.pucminas.academico.exception.RabbitMqPublishException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class AlunoEventProducer {

    private static final Logger log = LoggerFactory.getLogger(AlunoEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public AlunoEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Publica no RabbitMQ. Falhas AMQP propagam como {@link RabbitMqPublishException}.
     */
    public void publicarAlunoCadastrado(AlunoCadastradoEvent evento) {
        log.info("[RABBITMQ] Publicando evento | eventId={} | correlationId={} | alunoId={} | routingKey={}",
                evento.getEventId(),
                evento.getCorrelationId(),
                evento.getAlunoId(),
                RabbitMQConfig.ROUTING_KEY);

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY,
                    evento,
                    mensagemInicial());
        } catch (AmqpException e) {
            log.error("[RABBITMQ][PUBLISH_ERROR] Falha ao publicar evento eventId={} routingKey={} erro={}",
                    evento.getEventId(), RabbitMQConfig.ROUTING_KEY, e.getMessage());
            throw new RabbitMqPublishException(
                    evento.getEventId(),
                    evento.getCorrelationId(),
                    RabbitMQConfig.ROUTING_KEY,
                    e);
        }

        log.info("[RABBITMQ] Evento publicado na exchange={} routingKey={}",
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY);
    }

    public void enviarParaRetry(AlunoCadastradoEvent evento, int proximaTentativa, int delayMs) {
        log.warn("[RETRY] Evento enviado para retry eventId={} | proximaTentativa={} | delayMs={}",
                evento.getEventId(), proximaTentativa, delayMs);

        rabbitTemplate.convertAndSend(
                "",
                RabbitMQConfig.QUEUE_RETRY,
                evento,
                mensagemComTentativa(proximaTentativa));
    }

    public void enviarParaDlq(AlunoCadastradoEvent evento, int tentativas, String motivo) {
        log.error("[DLQ] Evento enviado para DLQ eventId={} | tentativas={} | motivo={}",
                evento.getEventId(), tentativas, motivo);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DLX,
                RabbitMQConfig.DLQ_ROUTING_KEY,
                evento,
                mensagemComTentativa(tentativas));
    }

    private MessagePostProcessor mensagemInicial() {
        return message -> {
            message.getMessageProperties().setHeader(RabbitMQConfig.HEADER_TENTATIVA, 1);
            return message;
        };
    }

    private MessagePostProcessor mensagemComTentativa(int tentativa) {
        return message -> {
            message.getMessageProperties().setHeader(RabbitMQConfig.HEADER_TENTATIVA, tentativa);
            return message;
        };
    }
}
