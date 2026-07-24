package com.tallerwebi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Clase principal de BarFinder API.
 *
 * <p><b>@EnableCaching (Paso 4):</b> activa la infraestructura de caché de Spring.
 * En desarrollo usa ConcurrentHashMap (en memoria, sin configuración extra).
 * Para producción con Redis: agregar spring-boot-starter-data-redis al pom.xml
 * y configurar {@code spring.cache.type=redis} + {@code spring.data.redis.host} en application.yml.
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
public class BarFinderApplication {

    public static void main(String[] args) {
        SpringApplication.run(BarFinderApplication.class, args);
    }
}