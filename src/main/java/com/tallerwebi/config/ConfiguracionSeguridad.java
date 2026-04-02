package com.tallerwebi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class ConfiguracionSeguridad {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        // 1. Permitimos el acceso público a las rutas de registro y recursos estáticos
                        .requestMatchers("/verificar-cuenta","/solicitar-reenvio","/procesar-reenvio", "procesar-verificacion", "/nuevo-cliente", "/nuevo-bar", "/registrar-bar", "/registrar-cliente", "/css/**", "/js/**", "/webjars/**").permitAll()
                        // 2. Cualquier otra ruta requiere autenticación
                        .anyRequest().authenticated()
                )
                // 3. Configuramos el login con OAuth2 (Cognito)
                .oauth2Login(oauth2 -> oauth2
                        .defaultSuccessUrl("/home", true)
                )
                // 4. Deshabilitamos CSRF momentáneamente para facilitar las pruebas del POST de registro
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}