package com.tallerwebi.shared.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @Mock
    private HttpServletRequest requestMock;

    @Mock
    private MethodArgumentNotValidException methodArgumentNotValidExceptionMock;

    @Mock
    private BindingResult bindingResultMock;

    @BeforeEach
    public void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        lenient().when(requestMock.getRequestURI()).thenReturn("/api/v1/test");
    }

    @Test
    public void testHandleConflictExceptions() {
        EmailAlreadyExistsException emailEx = new EmailAlreadyExistsException();
        ResponseEntity<ApiErrorResponse> res1 = exceptionHandler.handleConflictExceptions(emailEx, requestMock);
        assertEquals(HttpStatus.CONFLICT, res1.getStatusCode());

        UsernameAlreadyExistsException userEx = new UsernameAlreadyExistsException();
        ResponseEntity<ApiErrorResponse> res2 = exceptionHandler.handleConflictExceptions(userEx, requestMock);
        assertEquals(HttpStatus.CONFLICT, res2.getStatusCode());
    }

    @Test
    public void testHandleValidationExceptions() {
        ObjectError error = new ObjectError("objectName", "Default error message");
        when(methodArgumentNotValidExceptionMock.getBindingResult()).thenReturn(bindingResultMock);
        when(bindingResultMock.getAllErrors()).thenReturn(List.of(error));

        ResponseEntity<ApiErrorResponse> res = exceptionHandler.handleValidationExceptions(methodArgumentNotValidExceptionMock, requestMock);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals("Default error message", res.getBody().getMessage());
    }

    @Test
    public void testHandleIllegalArgumentException() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid arg");
        ResponseEntity<ApiErrorResponse> res = exceptionHandler.handleIllegalArgumentException(ex, requestMock);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals("Invalid arg", res.getBody().getMessage());
    }

    @Test
    public void testHandleGenericException() {
        Exception ex = new Exception("Something broke");
        ResponseEntity<ApiErrorResponse> res = exceptionHandler.handleGenericException(ex, requestMock);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
        assertEquals("Something broke", res.getBody().getMessage());
    }

    @Test
    public void testApiErrorResponseGettersSetters() {
        ApiErrorResponse dto = new ApiErrorResponse(400, "Bad Request", "Error", "/api/v1/test");
        assertEquals(400, dto.getStatus());
        assertEquals("Bad Request", dto.getError());
        assertEquals("Error", dto.getMessage());
        assertEquals("/api/v1/test", dto.getPath());
        assertNotNull(dto.getTimestamp());
    }
}
