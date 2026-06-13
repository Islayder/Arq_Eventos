package br.edu.pucminas.academico.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class RabbitMqPublishException extends BaseApplicationException {

    public RabbitMqPublishException(UUID eventId, UUID correlationId, String routingKey, Throwable cause) {
        super(
                ErrorCode.RABBITMQ_PUBLISH_ERROR,
                ErrorComponent.RABBITMQ,
                HttpStatus.SERVICE_UNAVAILABLE,
                "Falha ao publicar evento no RabbitMQ (routingKey=" + routingKey + ")",
                eventId,
                correlationId,
                null,
                cause);
    }
}
