package com.tallerwebi.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Profile;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class OpenApiConfigTest {

    @Test
    public void testCustomOpenAPI() {
        OpenApiConfig config = new OpenApiConfig();
        OpenAPI openAPI = config.customOpenAPI();
        assertNotNull(openAPI);
        assertNotNull(openAPI.getInfo());
    }

    @Test
    public void testOpenApiConfigHasNonProdProfileAnnotation() {
        Profile profileAnnotation = OpenApiConfig.class.getAnnotation(Profile.class);
        assertNotNull(profileAnnotation, "OpenApiConfig should have @Profile annotation");
        assertArrayEquals(new String[]{"!prod"}, profileAnnotation.value());
    }
}
