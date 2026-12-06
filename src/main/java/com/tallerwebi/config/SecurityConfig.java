package com.tallerwebi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * BarFinder Security Configuration.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @Value("${aws.cognito.client-id:${AWS_COGNITO_CLIENT_ID:2khbg32qg25k008sjd0lavj9dc}}")
    private String clientId;

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withIssuerLocation(issuerUri).build();

        OAuth2TokenValidator<Jwt> withIssuer = JwtValidators.createDefaultWithIssuer(issuerUri);
        OAuth2TokenValidator<Jwt> audienceValidator = new CognitoJwtClaimValidator(clientId);
        OAuth2TokenValidator<Jwt> combinedValidator = new DelegatingOAuth2TokenValidator<>(withIssuer, audienceValidator);

        jwtDecoder.setJwtValidator(combinedValidator);
        return jwtDecoder;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .cors(org.springframework.security.config.Customizer.withDefaults())
            .headers(headers -> headers
                    .httpStrictTransportSecurity(hsts -> hsts
                            .includeSubDomains(true)
                            .preload(true)
                            .maxAgeInSeconds(31536000)
                    )
                    .contentSecurityPolicy(csp -> csp
                            .policyDirectives("default-src 'self'")
                    )
                    .referrerPolicy(referrer -> referrer
                            .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                    )
                    .permissionsPolicy(permissions -> permissions
                            .policy("geolocation=(), microphone=(), camera=()")
                    )
            )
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
                    .requestMatchers("/api/v1/auth/sync-federated").authenticated()

                    // Protected logout endpoint (requiere JWT autenticado de Cognito)
                    .requestMatchers("/api/v1/auth/logout").authenticated()

                    // Protected change-password endpoint (requiere JWT autenticado de Cognito)
                    .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/v1/auth/change-password").authenticated()

                    // Public auth endpoints
                    .requestMatchers("/api/v1/auth/**").permitAll()

                    // Public search & menu browsing endpoints
                    .requestMatchers(
                            "/api/v1/search",
                            "/api/v1/branches/*/menus/active",
                            "/api/v1/branches/*/menus/current"
                    ).permitAll()
                    .requestMatchers(
                            org.springframework.http.HttpMethod.GET,
                            "/api/v1/branches/*/menus",
                            "/api/v1/branches/*/menus/*",
                            "/api/v1/branches/*/schedules"
                    ).permitAll()

                    // Public brand profile and public branch profile (single path segment, GET only).
                    // ORDER MATTERS (first match wins): "/api/v1/brands/me" must be declared BEFORE the
                    // "/api/v1/brands/*" wildcard, otherwise "/me" would be exposed publicly.
                    // The list endpoints "/api/v1/branches" and "/api/v1/products" are NOT matched by these
                    // single-segment patterns and stay protected (@PreAuthorize hasRole('BAR')).
                    .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/brands/me").authenticated()
                    .requestMatchers(
                            org.springframework.http.HttpMethod.GET,
                            "/api/v1/brands/*",
                            "/api/v1/branches/*"
                    ).permitAll()

                    // All other endpoints require a valid JWT. Role-based access is enforced
                    // per method with @PreAuthorize (see @EnableMethodSecurity) and resource
                    // ownership is verified in the service layer.
                    .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> jwt
                            .decoder(jwtDecoder())
                            .jwtAuthenticationConverter(jwtAuthenticationConverter()))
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
