package com.tallerwebi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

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

                    // Endpoints públicos de autenticación, registro y verificación
                    .requestMatchers("/api/v1/auth/**").permitAll()

                    // Assets estáticos
                    .requestMatchers("/css/**", "/js/**", "/img/**").permitAll()

                    // Endpoints específicos por rol
                    .requestMatchers("/api/v1/cliente/**").hasRole("CLIENTE")
                    .requestMatchers("/api/v1/dueno/**", "/api/v1/bar/**").hasAnyRole("BAR", "DUENO")
                    .requestMatchers("/api/v1/encargado/**").hasRole("ENCARGADO")

                    // Todo lo demás requiere un JWT válido
                    .anyRequest().authenticated()
            )

            // ── 4. RESOURCE SERVER: valida JWTs emitidos por AWS Cognito ──────
            // Spring descarga las claves públicas del endpoint JWKS de Cognito
            // y mapea las autoridades basándose en la claim "cognito:groups"
            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );

        return http.build();
    }

    /**
     * Mapea la claim "cognito:groups" contenida en los JWT emitidos por AWS Cognito
     * a autoridades de Spring Security (GrantedAuthority).
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        Converter<Jwt, Collection<GrantedAuthority>> cognitoAuthoritiesConverter = jwt -> {
            List<String> groups = jwt.getClaimAsStringList("cognito:groups");
            if (groups == null || groups.isEmpty()) {
                return Collections.emptyList();
            }
            return groups.stream()
                    .map(group -> {
                        String authority = group.startsWith("ROLE_") ? group : "ROLE_" + group;
                        return new SimpleGrantedAuthority(authority);
                    })
                    .collect(Collectors.toList());
        };

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(cognitoAuthoritiesConverter);
        return jwtAuthenticationConverter;
    }
}