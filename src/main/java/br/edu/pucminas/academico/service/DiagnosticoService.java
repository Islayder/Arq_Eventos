package br.edu.pucminas.academico.service;

import br.edu.pucminas.academico.config.RabbitMQConfig;
import br.edu.pucminas.academico.dto.DiagnosticoResponse;
import br.edu.pucminas.academico.model.StatusOutboxEvent;
import br.edu.pucminas.academico.repository.AlunoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.connection.Connection;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.stereotype.Service;

@Service
public class DiagnosticoService {

    private static final Logger log = LoggerFactory.getLogger(DiagnosticoService.class);

    private final AlunoRepository alunoRepository;
    private final ConnectionFactory connectionFactory;
    private final ConsumerControlService consumerControlService;
    private final OutboxEventService outboxEventService;

    public DiagnosticoService(AlunoRepository alunoRepository,
                              ConnectionFactory connectionFactory,
                              ConsumerControlService consumerControlService,
                              OutboxEventService outboxEventService) {
        this.alunoRepository = alunoRepository;
        this.connectionFactory = connectionFactory;
        this.consumerControlService = consumerControlService;
        this.outboxEventService = outboxEventService;
    }

    public DiagnosticoResponse obterDiagnostico() {
        DiagnosticoResponse response = new DiagnosticoResponse();
        response.setApi("UP");
        response.setFilaPrincipal(RabbitMQConfig.QUEUE_MAIN);

        String databaseStatus = verificarDatabase();
        response.setDatabase(databaseStatus);

        String rabbitStatus = verificarRabbitMq();
        response.setRabbitmq(rabbitStatus);

        response.setOutboxBacklog(outboxEventService.contarBacklog());
        response.setOutboxFalhasTemporarias(
                outboxEventService.contarPorStatus(StatusOutboxEvent.FALHA_TEMPORARIA));

        boolean consumerAtivo = false;
        if ("UP".equals(rabbitStatus)) {
            consumerAtivo = consumerControlService.isConsumerAtivoSeguro();
        }
        response.setConsumerAtivo(consumerAtivo);

        response.setObservacao(montarObservacao(rabbitStatus, consumerAtivo, response.getOutboxBacklog()));

        log.info("[DIAGNOSTICO] api=UP database={} rabbitmq={} consumerAtivo={} outboxBacklog={}",
                databaseStatus, rabbitStatus, consumerAtivo, response.getOutboxBacklog());

        return response;
    }

    private String verificarDatabase() {
        try {
            alunoRepository.count();
            return "UP";
        } catch (Exception e) {
            log.error("[DATABASE] Falha no health check | erro={}", e.getMessage());
            return "DOWN";
        }
    }

    private String verificarRabbitMq() {
        try (Connection connection = connectionFactory.createConnection()) {
            if (connection != null && connection.isOpen()) {
                return "UP";
            }
            return "DOWN";
        } catch (Exception e) {
            log.warn("[DIAGNOSTICO] RabbitMQ DOWN | erro={}", e.getMessage());
            return "DOWN";
        }
    }

    private String montarObservacao(String rabbitStatus, boolean consumerAtivo, long backlog) {
        if ("DOWN".equals(rabbitStatus)) {
            return "API pode continuar salvando alunos na Outbox; publicação será retomada quando o RabbitMQ voltar.";
        }
        if (!consumerAtivo) {
            return "RabbitMQ operacional, mas o consumer está pausado ou indisponível. Mensagens podem acumular na fila.";
        }
        if (backlog > 0) {
            return "Sistema operacional com backlog na Outbox (" + backlog + " evento(s) aguardando publicação).";
        }
        return "Sistema operacional. Processamento assíncrono ativo.";
    }
}
