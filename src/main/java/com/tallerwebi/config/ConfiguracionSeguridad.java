package com.tallerwebi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.beans.factory.annotation.Value;

@Configuration
@EnableWebSecurity
public class ConfiguracionSeguridad {

    @Value("${spring.security.oauth2.client.registration.cognito.client-id}")
    private String clientId;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        // 1. Pegá acá el dominio exacto que copiaste de la consola de AWS
        String dominioCognito = "https://us-east-2e7u1482kn.auth.us-east-2.amazoncognito.com";

        // 2. Armamos la URL oficial de cierre de sesión de AWS
        String logoutUrl = dominioCognito + "/logout?client_id=" + clientId + "&logout_uri=http://localhost:8080/";

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/nuevo-encargado", "/registrar-encargado", "/nuevo-cliente", "/registrar-cliente", "/nuevo-bar", "/registrar-bar", "/verificar-cuenta", "/procesar-verificacion", "/solicitar-reenvio", "/procesar-reenvio").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/img/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2
                        .defaultSuccessUrl("/home", true)
                )
                // 3. AGREGAMOS EL BLOQUE DE LOGOUT
                .logout(logout -> logout
                        .logoutSuccessUrl(logoutUrl) // Redirige a Amazon para matar la sesión
                        .invalidateHttpSession(true) // Mata la sesión de Spring Boot
                        .clearAuthentication(true)   // Limpia los datos de seguridad locales
                        .permitAll()
                );

        return http.build();
    }
}