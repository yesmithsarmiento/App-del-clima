package com.example.weatherapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Punto de entrada de la Aplicacion del Clima.
 *
 * @EnableCaching activa el soporte de cache de Spring, usado por
 * WeatherService para evitar llamadas repetidas innecesarias a la
 * API externa (funcionalidad avanzada solicitada en el ejercicio).
 */
@SpringBootApplication
@EnableCaching
public class WeatherAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeatherAppApplication.class, args);
    }
}
