package br.edu.pucminas.academico.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BaseApplicationException {

    public ResourceNotFoundException(String message) {
        super(ErrorCode.RESOURCE_NOT_FOUND, ErrorComponent.API, HttpStatus.NOT_FOUND,
                message, null, null, null, null);
    }
}
