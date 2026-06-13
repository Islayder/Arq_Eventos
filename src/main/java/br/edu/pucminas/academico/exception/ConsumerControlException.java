package br.edu.pucminas.academico.exception;

import org.springframework.http.HttpStatus;

public class ConsumerControlException extends BaseApplicationException {

    public ConsumerControlException(String message, Throwable cause) {
        super(
                ErrorCode.CONSUMER_CONTROL_ERROR,
                ErrorComponent.CONSUMER,
                HttpStatus.SERVICE_UNAVAILABLE,
                message,
                null,
                null,
                null,
                cause);
    }
}
