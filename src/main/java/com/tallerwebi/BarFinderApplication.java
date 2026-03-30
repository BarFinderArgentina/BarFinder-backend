package com.tallerwebi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing // Esto reemplaza la configuración manual de auditoría que armamos antes
public class BarFinderApplication {

    public static void main(String[] args) {
        SpringApplication.run(BarFinderApplication.class, args);
    }
}