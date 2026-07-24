package com.tallerwebi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de seguridad de BarFinder API.
 *
 * <p><b>Migración stateful → stateless:</b>
 * <ul>
 *   <li><b>ANTES:</b> {@code .oauth2Login()} con sesión HTTP + Thymeleaf Security.
 *       Spring mantenía una sesión por usuario en memoria/disco.</li>
 *   <li><b>AHORA:</b> {@code .oauth2ResourceServer(jwt → ...)} con política
 *       {@code STATELESS}. Spring no crea ninguna HttpSession; cada request
 *       debe incluir un Bearer JWT válido emitido por AWS Cognito.</li>
 * </ul>
 *
 * <p><b>Flujo de autenticación nuevo:</b>
 * <ol>
 *   <li>El cliente (app mobile / SPA) autentica contra AWS Cognito y obtiene un id_token JWT.</li>
 *   <li>Incluye el token en el header: {@code Authorization: Bearer <jwt>}</li>
 *   <li>Spring verifica la firma del JWT contra las claves públicas de Cognito (JWKS endpoint).</li>
 *   <li>Si es válido, el {@code JwtAuthenticationToken} queda disponible como
 *       {@code @AuthenticationPrincipal Jwt} en el controlador.</li>
 * </ol>
 */
@Configuration
@EnableWebSecurity
public class ConfiguracionSeguridad {

    /**
     * URI del emisor de JWT — debe coincidir con el issuer del pool de Cognito.
     * Configurado en application.yml bajo spring.security.oauth2.resourceserver.jwt.issuer-uri
     */
    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            // ── 0. SOPORTE DE CORS EN SPRING SECURITY ───────────────────────
            .cors(org.springframework.security.config.Customizer.withDefaults())

            // ── 1. POLÍTICA DE SESIÓN: STATELESS ──────────────────────────────
            // Ninguna HttpSession será creada ni utilizada.
            // Cada request es autónomo y debe traer su JWT.
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // ── 2. CSRF: deshabilitado para APIs stateless ─────────────────────
            // El CSRF solo es relevante cuando se usan cookies de sesión.
            // Con JWT Bearer tokens, el ataque CSRF no aplica.
            .csrf(csrf -> csrf.disable())

            // ── 3. REGLAS DE AUTORIZACIÓN ─────────────────────────────────────
            .authorizeHttpRequests(auth -> auth
                    // Endpoints públicos de Swagger / OpenAPI UI
                    .requestMatchers(
                            "/v3/api-docs/**",
                            "/swagger-ui/**",
                            "/swagger-ui.html"
                    ).permitAll()

                    // Endpoints públicos de registro / verificación
                    .requestMatchers(
                            "/api/v1/auth/registrar",
                            "/api/v1/auth/verificar",
                            "/api/v1/auth/reenviar"
                    ).permitAll()

                    // Assets estáticos
                    .requestMatchers("/css/**", "/js/**", "/img/**").permitAll()

                    // Todo lo demás requiere un JWT válido
                    .anyRequest().authenticated()
            )

            // ── 4. RESOURCE SERVER: valida JWTs emitidos por AWS Cognito ──────
            // Spring descarga las claves públicas del endpoint JWKS de Cognito
            // (derivado del issuer-uri) y valida la firma de cada token entrante.
            // NO se necesita gestionar claves manualmente.
            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> {}) // Configuración inyectada desde application.yml
            );

        return http.build();
    }
}