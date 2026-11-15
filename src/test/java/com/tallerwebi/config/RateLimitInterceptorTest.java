package com.tallerwebi.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.tallerwebi.shared.exception.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RateLimitInterceptorTest {

    private RateLimitInterceptor interceptor;

    @Mock
    private HttpServletRequest requestMock;

    @Mock
    private HttpServletResponse responseMock;

    private StringWriter responseWriter;

    @BeforeEach
    public void setUp() throws Exception {
        // Interceptor con límite bajo para testing rápido: 2 peticiones por minuto
        interceptor = new RateLimitInterceptor(2, Duration.ofMinutes(1));
        responseWriter = new StringWriter();
        lenient().when(responseMock.getWriter()).thenReturn(new PrintWriter(responseWriter));
        lenient().when(requestMock.getRequestURI()).thenReturn("/api/v1/auth/login");
    }

    @Test
    public void testAllowsRequestsWithinLimit() throws Exception {
        when(requestMock.getRemoteAddr()).thenReturn("192.168.1.100");

        assertTrue(interceptor.preHandle(requestMock, responseMock, new Object()));
        assertTrue(interceptor.preHandle(requestMock, responseMock, new Object()));
    }

    @Test
    public void testBlocksRequestsExceedingLimitWith429() throws Exception {
        when(requestMock.getRemoteAddr()).thenReturn("192.168.1.200");

        // Las dos primeras peticiones pasan
        assertTrue(interceptor.preHandle(requestMock, responseMock, new Object()));
        assertTrue(interceptor.preHandle(requestMock, responseMock, new Object()));

        // La tercera petición debe ser bloqueada
        boolean allowed = interceptor.preHandle(requestMock, responseMock, new Object());
        assertFalse(allowed);

        verify(responseMock, times(1)).setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        verify(responseMock, times(1)).setContentType("application/json");

        String responseBody = responseWriter.toString();
        assertNotNull(responseBody);
        assertTrue(responseBody.contains("429"));
        assertTrue(responseBody.contains("Too Many Requests"));
        assertTrue(responseBody.contains("/api/v1/auth/login"));

        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        ApiErrorResponse error = mapper.readValue(responseBody, ApiErrorResponse.class);
        assertEquals(429, error.getStatus());
        assertEquals("/api/v1/auth/login", error.getPath());
    }

    @Test
    public void testResolvesClientIpFromXForwardedForHeader() throws Exception {
        when(requestMock.getHeader("X-Forwarded-For")).thenReturn("203.0.113.195, 70.41.3.18, 150.172.238.178");

        String resolvedIp = interceptor.resolveClientIp(requestMock);
        assertEquals("203.0.113.195", resolvedIp);
    }

    @Test
    public void testDifferentIpsHaveIndependentBuckets() throws Exception {
        when(requestMock.getRemoteAddr()).thenReturn("10.0.0.1");
        assertTrue(interceptor.preHandle(requestMock, responseMock, new Object()));
        assertTrue(interceptor.preHandle(requestMock, responseMock, new Object()));
        assertFalse(interceptor.preHandle(requestMock, responseMock, new Object()));

        // Otra IP aún tiene capacidad disponible
        HttpServletRequest requestMock2 = mock(HttpServletRequest.class);
        when(requestMock2.getRemoteAddr()).thenReturn("10.0.0.2");

        assertTrue(interceptor.preHandle(requestMock2, responseMock, new Object()));
    }

    @Test
    public void testDefaultConstructor() {
        RateLimitInterceptor defaultInterceptor = new RateLimitInterceptor();
        assertNotNull(defaultInterceptor.getBuckets());
    }
}
