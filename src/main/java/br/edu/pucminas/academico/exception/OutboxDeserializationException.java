package br.edu.pucminas.academico.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class OutboxDeserializationException extends BaseApplicationException {

    public OutboxDeserializationException(UUID eventId, Throwable cause) {
        super(
                ErrorCode.OUTBOX_DESERIALIZATION_ERROR,
                ErrorComponent.OUTBOX,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Falha ao desserializar payload da Outbox",
                eventId,
                null,
                null,
                cause);
    }
}
