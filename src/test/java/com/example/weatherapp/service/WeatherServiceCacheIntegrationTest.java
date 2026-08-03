package com.example.weatherapp.service;

import com.example.weatherapp.model.OpenWeatherMapResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Prueba de integracion que levanta un contexto minimo de Spring (no el
 * contexto completo de Spring Boot, para que sea rapida) con @EnableCaching
 * activo, para comprobar que la funcionalidad avanzada de cache realmente
 * evita llamadas repetidas a la API externa cuando se pide el clima de la
 * misma ciudad varias veces.
 */
@SpringJUnitConfig(WeatherServiceCacheIntegrationTest.TestConfig.class)
class WeatherServiceCacheIntegrationTest {

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private RestTemplate restTemplate;

    @Test
    void deberiaLlamarALaApiUnaSolaVezParaLaMismaCiudad() {
        OpenWeatherMapResponse response = new OpenWeatherMapResponse();
        response.setName("Bogota");
        OpenWeatherMapResponse.Main main = new OpenWeatherMapResponse.Main();
        main.setTemp(19.0);
        main.setFeels_like(19.0);
        main.setHumidity(65);
        response.setMain(main);

        when(restTemplate.getForObject(anyString(), eq(OpenWeatherMapResponse.class)))
                .thenReturn(response);

        weatherService.getWeatherByCity("Bogota");
        weatherService.getWeatherByCity("Bogota");
        weatherService.getWeatherByCity("bogota"); // misma clave normalizada (case-insensitive)

        // Aunque se llamo 3 veces al servicio, la API externa solo debio
        // consultarse una vez gracias a la cache.
        verify(restTemplate, times(1)).getForObject(anyString(), eq(OpenWeatherMapResponse.class));
    }

    @Configuration
    @EnableCaching
    static class TestConfig {

        @Bean
        public RestTemplate restTemplate() {
            return mock(RestTemplate.class);
        }

        @Bean
        public CacheManager cacheManager() {
            return new ConcurrentMapCacheManager("weather");
        }

        @Bean
        public WeatherService weatherService(RestTemplate restTemplate) {
            WeatherService service = new WeatherService(restTemplate);
            ReflectionTestUtils.setField(service, "apiKey", "fake-api-key");
            ReflectionTestUtils.setField(service, "apiUrl",
                    "https://api.openweathermap.org/data/2.5/weather");
            return service;
        }
    }
}
