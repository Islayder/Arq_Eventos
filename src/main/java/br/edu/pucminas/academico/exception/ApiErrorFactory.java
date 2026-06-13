package br.edu.pucminas.academico.exception;

import br.edu.pucminas.academico.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public final class ApiErrorFactory {

    private ApiErrorFactory() {
    }

    public static ApiErrorResponse from(
            HttpStatus httpStatus,
            ErrorCode errorCode,
            String component,
            String message,
            HttpServletRequest request,
            UUID eventId,
            UUID correlationId,
            Object details) {

        ApiErrorResponse response = new ApiErrorResponse();
        response.setTimestamp(LocalDateTime.now().toString());
        response.setStatus(httpStatus.value());
        response.setError(httpStatus.getReasonPhrase());
        response.setErrorCode(errorCode.name());
        response.setMessage(message);
        response.setComponent(component);
        response.setPath(request != null ? request.getRequestURI() : null);
        response.setEventId(eventId);
        response.setCorrelationId(correlationId);
        response.setDetails(details);
        return response;
    }

    public static ApiErrorResponse from(BaseApplicationException ex, HttpServletRequest request) {
        return from(
                ex.getHttpStatus(),
                ex.getErrorCode(),
                ex.getComponent(),
                ex.getMessage(),
                request,
                ex.getEventId(),
                ex.getCorrelationId(),
                ex.getDetails());
    }

    public static Map<String, String> validationDetails(
            org.springframework.validation.BindingResult bindingResult) {
        return bindingResult.getFieldErrors().stream()
                .collect(Collectors.toMap(
                        org.springframework.validation.FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "inválido",
                        (a, b) -> a + "; " + b,
                        LinkedHashMap::new));
    }
}
