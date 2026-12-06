package com.tallerwebi.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

import static org.mockito.Mockito.*;

public class WebMvcConfigTest {

    @Test
    public void testAddInterceptorsRegistersRateLimitOnAuthEndpoints() {
        RateLimitInterceptor interceptorMock = mock(RateLimitInterceptor.class);
        WebMvcConfig webMvcConfig = new WebMvcConfig(interceptorMock);

        InterceptorRegistry registryMock = mock(InterceptorRegistry.class);
        InterceptorRegistration registrationMock = mock(InterceptorRegistration.class);

        when(registryMock.addInterceptor(interceptorMock)).thenReturn(registrationMock);
        when(registrationMock.addPathPatterns("/api/v1/auth/**")).thenReturn(registrationMock);

        webMvcConfig.addInterceptors(registryMock);

        verify(registryMock, times(1)).addInterceptor(interceptorMock);
        verify(registrationMock, times(1)).addPathPatterns("/api/v1/auth/**");
    }
}
