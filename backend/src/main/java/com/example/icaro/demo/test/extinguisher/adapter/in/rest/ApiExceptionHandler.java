package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import com.example.icaro.demo.test.extinguisher.domain.*;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class ApiExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException exception) {
        logHandledClientError(exception);
        Map<String, String> fields = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error -> fields.putIfAbsent(
                error.getField(), error.getDefaultMessage() == null ? "Valor inválido." : error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("message", "Revise os campos informados.", "errors", fields));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> invalidBody(HttpMessageNotReadableException exception) {
        logHandledClientError(exception);
        return ResponseEntity.badRequest().body(Map.of("message", "O corpo da requisição é inválido ou contém um valor não reconhecido."));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(NotFoundException exception) {
        logHandledClientError(exception);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(BusinessConflictException.class)
    public ResponseEntity<Map<String, String>> conflict(BusinessConflictException exception) {
        logHandledClientError(exception);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(InvalidOperationException.class)
    public ResponseEntity<Map<String, String>> invalidOperation(InvalidOperationException exception) {
        logHandledClientError(exception);
        return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> persistenceConflict(DataIntegrityViolationException exception) {
        logHandledClientError(exception);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "Não foi possível salvar: confira se o número de série já está cadastrado."));
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, jakarta.persistence.OptimisticLockException.class})
    public ResponseEntity<Map<String, String>> concurrentWorkflowUpdate(Exception exception) {
        logHandledClientError(exception);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "O item foi atualizado por outra operação. Atualize a ordem e tente novamente."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> unexpected(Exception exception) {
        if (exception instanceof ErrorResponse errorResponse) {
            HttpStatusCode status = errorResponse.getStatusCode();
            if (status.is4xxClientError()) {
                logHandledClientError(exception);
                return ResponseEntity.status(status)
                        .body(Map.of("message", "A solicitação não pôde ser processada."));
            }
        }

        LOGGER.error("Unexpected backend failure requestId={}", MDC.get("requestId"), exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Ocorreu um erro interno. Tente novamente mais tarde."));
    }

    private static void logHandledClientError(Exception exception) {
        LOGGER.debug("Handled client error requestId={} exceptionType={}", MDC.get("requestId"),
                exception.getClass().getSimpleName());
    }
}
