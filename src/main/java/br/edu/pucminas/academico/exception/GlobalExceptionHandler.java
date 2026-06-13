package br.edu.pucminas.academico.exception;

import br.edu.pucminas.academico.dto.ApiErrorResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.AmqpIOException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BaseApplicationException.class)
    public ResponseEntity<ApiErrorResponse> handleBaseApplication(
            BaseApplicationException ex,
            HttpServletRequest request) {
        log.warn("[API] Erro tratado | errorCode={} | component={} | path={} | msg={}",
                ex.getErrorCode(), ex.getComponent(), request.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ApiErrorFactory.from(ex, request));
    }

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<ApiErrorResponse> handleEmailDuplicado(
            EmailJaCadastradoException ex,
            HttpServletRequest request) {
        ApiErrorResponse body = ApiErrorFactory.from(
                HttpStatus.CONFLICT,
                ErrorCode.EVENT_PROCESSING_ERROR,
                ErrorComponent.API,
                ex.getMessage(),
                request,
                null,
                null,
                null);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        Map<String, String> details = ApiErrorFactory.validationDetails(ex.getBindingResult());
        String mensagem = details.values().stream().findFirst()
                .orElse("Dados de entrada inválidos");
        ApiErrorResponse body = ApiErrorFactory.from(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_ERROR,
                ErrorComponent.API_VALIDATION,
                mensagem,
                request,
                null,
                null,
                details);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {
        ApiErrorResponse body = ApiErrorFactory.from(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_ERROR,
                ErrorComponent.API_VALIDATION,
                ex.getMessage(),
                request,
                null,
                null,
                null);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleEntityNotFound(
            EntityNotFoundException ex,
            HttpServletRequest request) {
        ApiErrorResponse body = ApiErrorFactory.from(
                HttpStatus.NOT_FOUND,
                ErrorCode.RESOURCE_NOT_FOUND,
                ErrorComponent.DATABASE,
                ex.getMessage() != null ? ex.getMessage() : "Recurso não encontrado",
                request,
                null,
                null,
                null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiErrorResponse> handleDataAccess(
            DataAccessException ex,
            HttpServletRequest request) {
        log.error("[DATABASE] Erro de acesso a dados | path={} | erro={}",
                request.getRequestURI(), ex.getMessage());
        ApiErrorResponse body = ApiErrorFactory.from(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.DATABASE_ERROR,
                ErrorComponent.DATABASE,
                "Erro ao acessar o banco de dados",
                request,
                null,
                null,
                null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    @ExceptionHandler({AmqpConnectException.class, AmqpIOException.class})
    public ResponseEntity<ApiErrorResponse> handleRabbitMqUnavailable(
            AmqpException ex,
            HttpServletRequest request) {
        log.error("[RABBITMQ] Broker indisponível | path={} | erro={}",
                request.getRequestURI(), ex.getMessage());
        ApiErrorResponse body = ApiErrorFactory.from(
                HttpStatus.SERVICE_UNAVAILABLE,
                ErrorCode.RABBITMQ_UNAVAILABLE,
                ErrorComponent.RABBITMQ,
                "RabbitMQ indisponível: " + ex.getMessage(),
                request,
                null,
                null,
                null);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    @ExceptionHandler(AmqpException.class)
    public ResponseEntity<ApiErrorResponse> handleAmqp(
            AmqpException ex,
            HttpServletRequest request) {
        log.error("[RABBITMQ] Erro AMQP | path={} | erro={}",
                request.getRequestURI(), ex.getMessage());
        ApiErrorResponse body = ApiErrorFactory.from(
                HttpStatus.SERVICE_UNAVAILABLE,
                ErrorCode.RABBITMQ_PUBLISH_ERROR,
                ErrorComponent.RABBITMQ,
                "Falha na comunicação com RabbitMQ: " + ex.getMessage(),
                request,
                null,
                null,
                null);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<ApiErrorResponse> handleJsonProcessing(
            JsonProcessingException ex,
            HttpServletRequest request) {
        log.error("[OUTBOX] Erro de serialização JSON | path={} | erro={}",
                request.getRequestURI(), ex.getMessage());
        ApiErrorResponse body = ApiErrorFactory.from(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.OUTBOX_SERIALIZATION_ERROR,
                ErrorComponent.OUTBOX,
                "Erro ao processar JSON do evento",
                request,
                null,
                null,
                null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenerica(
            Exception ex,
            HttpServletRequest request) {
        log.error("[API] Erro interno não tratado | path={} | erro={}",
                request.getRequestURI(), ex.getMessage(), ex);
        ApiErrorResponse body = ApiErrorFactory.from(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.INTERNAL_ERROR,
                ErrorComponent.API,
                "Erro interno do servidor",
                request,
                null,
                null,
                null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
