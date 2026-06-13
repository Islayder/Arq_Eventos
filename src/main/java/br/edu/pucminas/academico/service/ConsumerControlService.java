package br.edu.pucminas.academico.service;

import br.edu.pucminas.academico.config.RabbitMQConfig;
import br.edu.pucminas.academico.dto.ConsumerStatusResponse;
import br.edu.pucminas.academico.exception.ConsumerControlException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.listener.MessageListenerContainer;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.stereotype.Service;

@Service
public class ConsumerControlService {

    private static final Logger log = LoggerFactory.getLogger(ConsumerControlService.class);

    private final RabbitListenerEndpointRegistry registry;

    public ConsumerControlService(RabbitListenerEndpointRegistry registry) {
        this.registry = registry;
    }

    public boolean isRunning() {
        return obterContainer().isRunning();
    }

    public boolean isConsumerAtivoSeguro() {
        try {
            return isRunning();
        } catch (Exception e) {
            log.warn("[CONSUMER] Não foi possível verificar status do listener | erro={}", e.getMessage());
            return false;
        }
    }

    public void pausar() {
        MessageListenerContainer container = obterContainer();
        if (container.isRunning()) {
            container.stop();
            log.info("[CONSUMER] Listener {} pausado", RabbitMQConfig.LISTENER_ALUNO_CADASTRADO);
        }
    }

    public void retomar() {
        MessageListenerContainer container = obterContainer();
        if (!container.isRunning()) {
            container.start();
            log.info("[CONSUMER] Listener {} retomado", RabbitMQConfig.LISTENER_ALUNO_CADASTRADO);
        }
    }

    public ConsumerStatusResponse consultarStatus() {
        boolean running = isRunning();
        log.info("[CONSUMER] Status listener {}: running={}",
                RabbitMQConfig.LISTENER_ALUNO_CADASTRADO, running);

        String mensagem = running ? "Consumidor ativo" : "Consumidor pausado";
        return new ConsumerStatusResponse(
                RabbitMQConfig.LISTENER_ALUNO_CADASTRADO,
                running,
                mensagem
        );
    }

    private MessageListenerContainer obterContainer() {
        MessageListenerContainer container = registry.getListenerContainer(
                RabbitMQConfig.LISTENER_ALUNO_CADASTRADO);
        if (container == null) {
            throw new ConsumerControlException(
                    "Listener não encontrado: " + RabbitMQConfig.LISTENER_ALUNO_CADASTRADO, null);
        }
        return container;
    }
}
