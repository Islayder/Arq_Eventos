package br.edu.pucminas.academico.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class EventNotFoundException extends BaseApplicationException {

    public EventNotFoundException(UUID eventId) {
        super(
                ErrorCode.EVENT_NOT_FOUND,
                ErrorComponent.API,
                HttpStatus.NOT_FOUND,
                "Evento não encontrado: " + eventId,
                eventId,
                null,
                null,
                null);
    }
}
