package br.edu.pucminas.academico.messaging;

import br.edu.pucminas.academico.config.RabbitMQConfig;
import br.edu.pucminas.academico.event.AlunoCadastradoEvent;
import br.edu.pucminas.academico.exception.EventoProcessamentoException;
import br.edu.pucminas.academico.service.AuditoriaService;
import br.edu.pucminas.academico.service.TentativaProcessamentoService;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Component
public class AlunoCadastradoConsumer {

    private static final Logger log = LoggerFactory.getLogger(AlunoCadastradoConsumer.class);
    private static final String TIPO_EVENTO = "AlunoCadastradoEvent";

    private final AuditoriaService auditoriaService;
    private final TentativaProcessamentoService tentativaProcessamentoService;
    private final AlunoEventProducer eventProducer;

    @Value("${academico.messaging.max-tentativas:3}")
    private int maxTentativas;

    @Value("${academico.messaging.retry-delay-ms:5000}")
    private int retryDelayMs;

    public AlunoCadastradoConsumer(AuditoriaService auditoriaService,
                                    TentativaProcessamentoService tentativaProcessamentoService,
                                    AlunoEventProducer eventProducer) {
        this.auditoriaService = auditoriaService;
        this.tentativaProcessamentoService = tentativaProcessamentoService;
        this.eventProducer = eventProducer;
    }

    @RabbitListener(
            id = RabbitMQConfig.LISTENER_ALUNO_CADASTRADO,
            queues = RabbitMQConfig.QUEUE_MAIN,
            containerFactory = "rabbitListenerContainerFactory",
            ackMode = "MANUAL"
    )
    public void consumir(AlunoCadastradoEvent evento, Message message, Channel channel) throws IOException {
        int tentativa = obterTentativa(message);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        LocalDateTime processadoEm = LocalDateTime.now();

        tentativaProcessamentoService.registrarInicio(evento, tentativa);

        log.info("[CONSUMER] Mensagem recebida | eventId={} | correlationId={} | alunoId={} | tentativa={} | publicadoEm={}",
                evento.getEventId(),
                evento.getCorrelationId(),
                evento.getAlunoId(),
                tentativa,
                evento.getPublicadoEm());

        try {
            processarTarefasSecundarias(evento, tentativa);

            long tempoMs = calcularTempoProcessamento(evento.getPublicadoEm(), processadoEm);
            auditoriaService.registrarSucesso(evento, TIPO_EVENTO, tentativa, processadoEm, tempoMs);
            tentativaProcessamentoService.registrarSucesso(evento, tentativa);

            log.info("[CONSUMER] Processamento concluído eventId={} | tempoProcessamentoMs={}",
                    evento.getEventId(), tempoMs);

            channel.basicAck(deliveryTag, false);
        } catch (Exception ex) {
            tratarFalha(evento, channel, deliveryTag, tentativa, processadoEm, ex);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_DLQ, containerFactory = "rabbitListenerContainerFactory")
    public void consumirDlq(AlunoCadastradoEvent evento, Message message, Channel channel) throws IOException {
        int tentativa = obterTentativa(message);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        LocalDateTime processadoEm = LocalDateTime.now();

        log.error("[DLQ] Mensagem na DLQ | eventId={} | correlationId={} | alunoId={} | tentativa={}",
                evento.getEventId(),
                evento.getCorrelationId(),
                evento.getAlunoId(),
                tentativa);

        auditoriaService.registrarDlq(evento, TIPO_EVENTO, tentativa, processadoEm,
                "Mensagem encaminhada para DLQ após esgotar tentativas");
        channel.basicAck(deliveryTag, false);
    }

    private void processarTarefasSecundarias(AlunoCadastradoEvent evento, int tentativa) throws InterruptedException {
        if (evento.isForcarErro()) {
            throw new EventoProcessamentoException(
                    "Falha simulada no processamento (forcarErro=true)",
                    evento.getEventId(),
                    evento.getCorrelationId());
        }

        log.info("[CONSUMER] Simulando processamento em segundo plano (1s) | eventId={} | tentativa={}",
                evento.getEventId(), tentativa);
        Thread.sleep(1000);

        log.info("[CONSUMER] Simulando envio de notificação | eventId={} | email={} | alunoId={}",
                evento.getEventId(), evento.getEmail(), evento.getAlunoId());
    }

    private void tratarFalha(AlunoCadastradoEvent evento, Channel channel, long deliveryTag,
                             int tentativa, LocalDateTime processadoEm, Exception ex) throws IOException {
        String erro = ex.getMessage();
        log.warn("[CONSUMER] Falha ao processar evento eventId={} | tentativaAtual={} | erro={}",
                evento.getEventId(), tentativa, erro);

        tentativaProcessamentoService.registrarFalha(evento, tentativa, erro);
        channel.basicAck(deliveryTag, false);

        if (tentativa < maxTentativas) {
            int proximaTentativa = tentativa + 1;
            eventProducer.enviarParaRetry(evento, proximaTentativa, retryDelayMs);
            tentativaProcessamentoService.registrarRetry(evento, proximaTentativa, erro);
            auditoriaService.registrarFalha(evento, TIPO_EVENTO, tentativa, processadoEm, erro);
        } else {
            eventProducer.enviarParaDlq(evento, tentativa, erro);
            tentativaProcessamentoService.registrarDlq(evento, tentativa, erro);
        }
    }

    private int obterTentativa(Message message) {
        Object header = message.getMessageProperties().getHeaders().get(RabbitMQConfig.HEADER_TENTATIVA);
        if (header instanceof Number number) {
            return number.intValue();
        }
        return 1;
    }

    private long calcularTempoProcessamento(LocalDateTime publicadoEm, LocalDateTime processadoEm) {
        if (publicadoEm == null) {
            return 0L;
        }
        return ChronoUnit.MILLIS.between(publicadoEm, processadoEm);
    }
}
