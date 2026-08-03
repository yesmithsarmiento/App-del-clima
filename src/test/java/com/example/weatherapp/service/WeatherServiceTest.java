package com.example.weatherapp.service;

import com.example.weatherapp.exception.WeatherServiceException;
import com.example.weatherapp.model.OpenWeatherMapResponse;
import com.example.weatherapp.model.WeatherData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de WeatherService.
 *
 * Se usa un RestTemplate simulado (mock) para no depender de la red ni
 * de una API key real durante las pruebas: esto hace que los tests sean
 * rapidos, deterministas y reproducibles en cualquier maquina o CI.
 *
 * La verificacion del comportamiento de la cache (@Cacheable) se hace en
 * WeatherServiceCacheIntegrationTest, que si levanta un contexto minimo
 * de Spring con @EnableCaching para probar el aspecto real.
 */
class WeatherServiceTest {

    private RestTemplate restTemplate;
    private WeatherService weatherService;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        weatherService = new WeatherService(restTemplate);
        // Inyectamos valores de configuracion manualmente (sin levantar Spring)
        ReflectionTestUtils.setField(weatherService, "apiKey", "fake-api-key");
        ReflectionTestUtils.setField(weatherService, "apiUrl",
                "https://api.openweathermap.org/data/2.5/weather");
    }

    @Test
    void deberiaDevolverElClimaCuandoLaApiRespondeCorrectamente() {
        OpenWeatherMapResponse response = buildFakeResponse("Bogota", "CO", 18.5, 17.9, 70, "nubes dispersas");
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherMapResponse.class)))
                .thenReturn(response);

        WeatherData data = weatherService.getWeatherByCity("Bogota");

        assertEquals("Bogota", data.getCity());
        assertEquals("CO", data.getCountry());
        assertEquals(18.5, data.getTemperature());
        assertEquals(70, data.getHumidity());
        assertEquals("nubes dispersas", data.getDescription());
    }

    @Test
    void deberiaLanzarExcepcionCuandoLaCiudadNoExiste() {
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherMapResponse.class)))
                .thenThrow(HttpClientErrorException.NotFound.class);

        WeatherServiceException ex = assertThrows(WeatherServiceException.class,
                () -> weatherService.getWeatherByCity("CiudadQueNoExiste"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void deberiaLanzarExcepcionCuandoHayTimeoutDeRed() {
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherMapResponse.class)))
                .thenThrow(new ResourceAccessException("timeout"));

        WeatherServiceException ex = assertThrows(WeatherServiceException.class,
                () -> weatherService.getWeatherByCity("Bogota"));

        assertEquals(HttpStatus.GATEWAY_TIMEOUT, ex.getStatus());
    }

    @Test
    void deberiaRechazarNombreDeCiudadVacio() {
        WeatherServiceException ex = assertThrows(WeatherServiceException.class,
                () -> weatherService.getWeatherByCity("  "));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void deberiaContinuarConLasDemasCiudadesSiUnaFalla() {
        OpenWeatherMapResponse ok = buildFakeResponse("Cali", "CO", 25.0, 26.0, 55, "soleado");
        when(restTemplate.getForObject(org.mockito.ArgumentMatchers.contains("Cali"), eq(OpenWeatherMapResponse.class)))
                .thenReturn(ok);
        when(restTemplate.getForObject(org.mockito.ArgumentMatchers.contains("CiudadInventada"), eq(OpenWeatherMapResponse.class)))
                .thenThrow(HttpClientErrorException.NotFound.class);

        var results = weatherService.getWeatherForCities(List.of("Cali", "CiudadInventada"));

        assertEquals(2, results.size());
        assertEquals(WeatherData.class, results.get("Cali").getClass());
        assertEquals(true, results.get("CiudadInventada") instanceof java.util.Map);
    }

    // --- Utilidades de la prueba ---

    private OpenWeatherMapResponse buildFakeResponse(String city, String country, double temp,
                                                       double feelsLike, int humidity, String description) {
        OpenWeatherMapResponse response = new OpenWeatherMapResponse();
        response.setName(city);

        OpenWeatherMapResponse.Sys sys = new OpenWeatherMapResponse.Sys();
        sys.setCountry(country);
        response.setSys(sys);

        OpenWeatherMapResponse.Main main = new OpenWeatherMapResponse.Main();
        main.setTemp(temp);
        main.setFeels_like(feelsLike);
        main.setHumidity(humidity);
        response.setMain(main);

        OpenWeatherMapResponse.WeatherDescription weatherDescription =
                new OpenWeatherMapResponse.WeatherDescription();
        weatherDescription.setDescription(description);
        response.setWeather(List.of(weatherDescription));

        return response;
    }
}
