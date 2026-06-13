package br.edu.pucminas.academico.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {

    public static final String EXCHANGE = "academico.events";
    public static final String ROUTING_KEY = "aluno.cadastrado";
    /** Alias didático — mesmo valor de {@link #ROUTING_KEY}. */
    public static final String ROUTING_KEY_ALUNO_CADASTRADO = ROUTING_KEY;

    public static final String QUEUE_MAIN = "fila.aluno-cadastrado";
    public static final String QUEUE_RETRY = "fila.aluno-cadastrado.retry";
    public static final String QUEUE_DLQ = "fila.aluno-cadastrado.dlq";

    public static final String DLX = "academico.events.dlx";
    public static final String DLQ_ROUTING_KEY = "aluno.cadastrado.dlq";

    public static final String HEADER_TENTATIVA = "x-tentativa";

    public static final String LISTENER_ALUNO_CADASTRADO = "alunoCadastradoListener";

    @Value("${academico.messaging.retry-delay-ms:5000}")
    private int retryDelayMs;

    @Bean
    public TopicExchange academicoEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange academicoEventsDlx() {
        return new TopicExchange(DLX, true, false);
    }

    @Bean
    public Queue filaAlunoCadastrado() {
        return QueueBuilder.durable(QUEUE_MAIN).build();
    }

    @Bean
    public Queue filaAlunoCadastradoRetry() {
        return QueueBuilder.durable(QUEUE_RETRY)
                .withArgument("x-message-ttl", retryDelayMs)
                .withArgument("x-dead-letter-exchange", EXCHANGE)
                .withArgument("x-dead-letter-routing-key", ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue filaAlunoCadastradoDlq() {
        return QueueBuilder.durable(QUEUE_DLQ).build();
    }

    @Bean
    public Binding bindingFilaPrincipal(Queue filaAlunoCadastrado, TopicExchange academicoEventsExchange) {
        return BindingBuilder.bind(filaAlunoCadastrado)
                .to(academicoEventsExchange)
                .with(ROUTING_KEY);
    }

    @Bean
    public Binding bindingFilaDlq(Queue filaAlunoCadastradoDlq, TopicExchange academicoEventsDlx) {
        return BindingBuilder.bind(filaAlunoCadastradoDlq)
                .to(academicoEventsDlx)
                .with(DLQ_ROUTING_KEY);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter messageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setAcknowledgeMode(org.springframework.amqp.core.AcknowledgeMode.MANUAL);
        factory.setPrefetchCount(1);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}
