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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * BarFinder Security Configuration.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .cors(org.springframework.security.config.Customizer.withDefaults())
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                    // Public OpenAPI / Swagger endpoints
                    .requestMatchers(
                            "/v3/api-docs/**",
                            "/swagger-ui/**",
                            "/swagger-ui.html"
                    ).permitAll()

                    // Protected federated sync endpoint (requiere JWT autenticado de Cognito)
                    .requestMatchers(
                            "/api/v1/auth/sync-federated",
                            "/api/auth/sync-federated"
                    ).authenticated()

                    // Protected logout endpoint (requiere JWT autenticado de Cognito)
                    .requestMatchers(
                            "/api/v1/auth/logout",
                            "/api/auth/logout"
                    ).authenticated()

                    // Public auth endpoints
                    .requestMatchers("/api/v1/auth/**", "/api/auth/**").permitAll()

                    // Public search & menu browsing endpoints
                    .requestMatchers(
                            "/api/v1/search", "/api/v1/branches/search**",
                            "/api/v1/branches/*/menus/active", "/api/branches/*/menus/active",
                            "/api/v1/branches/*/menus/current", "/api/branches/*/menus/current"
                    ).permitAll()

                    // Static assets
                    .requestMatchers("/css/**", "/js/**", "/img/**").permitAll()

                    // Role-specific endpoints
                    .requestMatchers("/api/v1/customer/**", "/api/v1/cliente/**").hasRole("CLIENTE")
                    .requestMatchers("/api/v1/owner/**", "/api/v1/dueno/**", "/api/v1/bar/**").hasAnyRole("BAR", "DUENO")
                    .requestMatchers("/api/v1/manager/**", "/api/v1/encargado/**").hasRole("ENCARGADO")

                    // All other endpoints require valid JWT authentication
                    .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );

        return http.build();
    }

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

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
