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

        BrandAlreadyExistsException brandEx = new BrandAlreadyExistsException("El dueño ya posee una marca registrada.");
        ResponseEntity<ApiErrorResponse> res3 = exceptionHandler.handleConflictExceptions(brandEx, requestMock);
        assertEquals(HttpStatus.CONFLICT, res3.getStatusCode());
        assertEquals("El dueño ya posee una marca registrada.", res3.getBody().getMessage());

        ConflictException conflictEx = new ConflictException("Conflicto general de negocio.");
        ResponseEntity<ApiErrorResponse> res4 = exceptionHandler.handleConflictExceptions(conflictEx, requestMock);
        assertEquals(HttpStatus.CONFLICT, res4.getStatusCode());
        assertEquals("Conflicto general de negocio.", res4.getBody().getMessage());
    }

    @Test
    public void testHandleDataIntegrityViolationException() {
        org.springframework.dao.DataIntegrityViolationException ex =
                new org.springframework.dao.DataIntegrityViolationException("Unique constraint violdated");
        ResponseEntity<ApiErrorResponse> res = exceptionHandler.handleDataIntegrityViolationException(ex, requestMock);
        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
        assertEquals("El recurso ya existe o viola una restricción de unicidad de la base de datos", res.getBody().getMessage());
        assertEquals("/api/v1/test", res.getBody().getPath());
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
    public void testHandleDomainExceptions() {
        DuplicateReviewException dupEx = new DuplicateReviewException("Duplicate review");
        ResponseEntity<ApiErrorResponse> resDup = exceptionHandler.handleConflictExceptions(dupEx, requestMock);
        assertEquals(HttpStatus.CONFLICT, resDup.getStatusCode());
        assertEquals("Duplicate review", resDup.getBody().getMessage());

        ResourceNotFoundException notFoundEx = new ResourceNotFoundException("Not found");
        ResponseEntity<ApiErrorResponse> resNotFound = exceptionHandler.handleNotFoundException(notFoundEx, requestMock);
        assertEquals(HttpStatus.NOT_FOUND, resNotFound.getStatusCode());
        assertEquals("Not found", resNotFound.getBody().getMessage());

        UnauthorizedVisitException unauthEx = new UnauthorizedVisitException("Forbidden visit");
        ResponseEntity<ApiErrorResponse> resUnauth = exceptionHandler.handleUnauthorizedVisitException(unauthEx, requestMock);
        assertEquals(HttpStatus.FORBIDDEN, resUnauth.getStatusCode());
        assertEquals("Forbidden visit", resUnauth.getBody().getMessage());

        BranchMismatchException mismatchEx = new BranchMismatchException("Branch mismatch");
        ResponseEntity<ApiErrorResponse> resMismatch = exceptionHandler.handleBranchMismatchException(mismatchEx, requestMock);
        assertEquals(HttpStatus.BAD_REQUEST, resMismatch.getStatusCode());
        assertEquals("Branch mismatch", resMismatch.getBody().getMessage());

        UnauthenticatedException unauthCredentialsEx = new UnauthenticatedException("Missing token");
        ResponseEntity<ApiErrorResponse> resUnauthenticated = exceptionHandler.handleUnauthenticatedException(unauthCredentialsEx, requestMock);
        assertEquals(HttpStatus.UNAUTHORIZED, resUnauthenticated.getStatusCode());
        assertEquals("Missing token", resUnauthenticated.getBody().getMessage());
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

