package br.edu.pucminas.academico.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class EventoProcessamentoException extends BaseApplicationException {

    public EventoProcessamentoException(String message, UUID eventId, UUID correlationId) {
        super(
                ErrorCode.CONSUMER_PROCESSING_ERROR,
                ErrorComponent.CONSUMER,
                HttpStatus.INTERNAL_SERVER_ERROR,
                message,
                eventId,
                correlationId,
                null,
                null);
    }
}
