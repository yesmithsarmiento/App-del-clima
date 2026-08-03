package com.example.weatherapp.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Configuracion general de la aplicacion.
 *
 * Se definen timeouts explicitos de conexion y lectura para el
 * RestTemplate: sin timeouts, una API externa lenta o caida podria dejar
 * los hilos de nuestra aplicacion bloqueados indefinidamente
 * (consideracion de robustez/seguridad ante fallos de terceros).
 */
@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
    }
}
