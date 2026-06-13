package br.edu.pucminas.academico.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class OutboxEventNotFoundException extends BaseApplicationException {

    public OutboxEventNotFoundException(UUID eventId) {
        super(
                ErrorCode.OUTBOX_EVENT_NOT_FOUND,
                ErrorComponent.OUTBOX,
                HttpStatus.NOT_FOUND,
                "Evento não encontrado na Outbox: " + eventId,
                eventId,
                null,
                null,
                null);
    }
}
