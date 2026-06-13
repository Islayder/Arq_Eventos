package br.edu.pucminas.academico.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class OutboxSerializationException extends BaseApplicationException {

    public OutboxSerializationException(UUID eventId, UUID correlationId, Throwable cause) {
        super(
                ErrorCode.OUTBOX_SERIALIZATION_ERROR,
                ErrorComponent.OUTBOX,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Falha ao serializar evento para a Outbox",
                eventId,
                correlationId,
                null,
                cause);
    }
}
