package com.tinyledger.api;

import com.tinyledger.exception.*;
import jakarta.validation.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LedgerControllerAdviceTest {

    private LedgerControllerAdvice underTest;

    @BeforeEach
    void setUp() {
        underTest = new LedgerControllerAdvice();
    }

    @Test
    void shouldHandleLedgerException() {
        LedgerException ex = new LedgerException("Insufficient balance");

        ResponseEntity<LedgerError> response = underTest.handleLedgerError(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Insufficient balance", response.getBody().message());
    }

    @Test
    void shouldHandleConstraintViolationException() {
        ConstraintViolation<?> mockViolation = mock(ConstraintViolation.class);
        Path mockPath = mock(Path.class);
        when(mockPath.toString()).thenReturn("amount");
        when(mockViolation.getPropertyPath()).thenReturn(mockPath);
        when(mockViolation.getMessage()).thenReturn("must be positive");
        ConstraintViolationException ex = new ConstraintViolationException(Set.of(mockViolation));

        ResponseEntity<RequestError> response = underTest.handleConstraintViolations(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        String message = response.getBody().message();
        assertTrue(message.contains("[amount - must be positive]"), "Expected message to contain violation details");
    }

    @Test
    void shouldHandleMethodArgumentNotValidException() {
        Object targetObject = new Object();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(targetObject, "transactionRequest");
        bindingResult.addError(new FieldError("transactionRequest", "amount", "must be greater than 0"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(mock(MethodParameter.class), bindingResult);

        ResponseEntity<RequestError> response = underTest.handleMethodArgumentNotValid(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        String message = response.getBody().message();
        assertTrue(message.contains("[amount - must be greater than 0]"), "Message should contain the expected error text");
    }

    @Test
    void shouldHandleGenericException() {
        Exception ex = new RuntimeException("Something failed");

        ResponseEntity<LedgerError> response = underTest.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("An unexpected error occurred", response.getBody().message());
    }
}