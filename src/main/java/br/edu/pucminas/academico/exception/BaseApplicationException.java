package br.edu.pucminas.academico.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class BaseApplicationException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String component;
    private final HttpStatus httpStatus;
    private final UUID eventId;
    private final UUID correlationId;
    private final Object details;

    public BaseApplicationException(
            ErrorCode errorCode,
            String component,
            HttpStatus httpStatus,
            String message,
            UUID eventId,
            UUID correlationId,
            Object details,
            Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.component = component;
        this.httpStatus = httpStatus;
        this.eventId = eventId;
        this.correlationId = correlationId;
        this.details = details;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getComponent() {
        return component;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public UUID getEventId() {
        return eventId;
    }

    public UUID getCorrelationId() {
        return correlationId;
    }

    public Object getDetails() {
        return details;
    }
}
