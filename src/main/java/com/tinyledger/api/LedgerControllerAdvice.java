package com.tinyledger.api;

import com.tinyledger.exception.*;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class LedgerControllerAdvice {

    @ExceptionHandler(LedgerException.class)
    public ResponseEntity<LedgerError> handleLedgerError(LedgerException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.badRequest().body(new LedgerError(ex.getMessage()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<RequestError> handleConstraintViolations(ConstraintViolationException ex) {
        StringBuilder message = new StringBuilder();
        ex.getConstraintViolations().forEach(violation ->
                message.append("[")
                        .append(violation.getPropertyPath().toString())
                        .append(" - ")
                        .append(violation.getMessage())
                        .append("], "));
        return ResponseEntity.badRequest().body(new RequestError(message.toString()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RequestError> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        StringBuilder message = new StringBuilder();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                message.append("[")
                        .append(error.getField())
                        .append(" - ")
                        .append(error.getDefaultMessage())
                        .append("], "));
        return ResponseEntity.badRequest().body(new RequestError(message.toString()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<LedgerError> handleGenericException(Exception ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new LedgerError("An unexpected error occurred"));
    }
}
