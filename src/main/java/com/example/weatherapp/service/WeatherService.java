package com.example.weatherapp.service;

import com.example.weatherapp.exception.WeatherServiceException;
import com.example.weatherapp.model.OpenWeatherMapResponse;
import com.example.weatherapp.model.WeatherData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio encargado de obtener el clima de una o varias ciudades
 * consultando la API externa de OpenWeatherMap.
 *
 * Funcionalidades avanzadas incluidas:
 *  - Cache en memoria por ciudad (@Cacheable) para reducir llamadas
 *    repetidas a la API externa (ahorra cuota/latencia).
 *  - Consulta de multiples ciudades en una sola operacion, tolerando
 *    fallos individuales sin abortar toda la peticion.
 */
@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private final RestTemplate restTemplate;

    // La API key NUNCA se hardcodea: se inyecta desde application.properties,
    // que a su vez la toma de una variable de entorno (ver README - seguridad).
    @Value("${openweathermap.api.key}")
    private String apiKey;

    @Value("${openweathermap.api.url}")
    private String apiUrl;

    public WeatherService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Obtiene el clima actual de una ciudad. El resultado se cachea por
     * nombre de ciudad (en minusculas) durante el tiempo configurado en
     * application.properties (spring.cache), evitando llamadas repetidas
     * a la API externa para la misma ciudad.
     */
    @Cacheable(value = "weather", key = "#city.toLowerCase()")
    public WeatherData getWeatherByCity(String city) {
        if (city == null || city.isBlank()) {
            throw new WeatherServiceException("El nombre de la ciudad no puede estar vacio",
                    HttpStatus.BAD_REQUEST);
        }

        if (apiKey == null || apiKey.isBlank()) {
            // Error de configuracion del servidor, no del usuario.
            log.error("OPENWEATHER_API_KEY no esta configurada");
            throw new WeatherServiceException(
                    "El servicio del clima no esta configurado correctamente. Intenta mas tarde.",
                    HttpStatus.SERVICE_UNAVAILABLE);
        }

        String url = UriComponentsBuilder.fromHttpUrl(apiUrl)
                .queryParam("q", city)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .queryParam("lang", "es")
                .toUriString();

        try {
            log.info("Consultando clima para la ciudad: {}", city);
            OpenWeatherMapResponse response = restTemplate.getForObject(url, OpenWeatherMapResponse.class);

            if (response == null || response.getMain() == null) {
                throw new WeatherServiceException(
                        "La API del clima devolvio una respuesta vacia o invalida",
                        HttpStatus.BAD_GATEWAY);
            }

            return mapToWeatherData(response);

        } catch (HttpClientErrorException.NotFound e) {
            throw new WeatherServiceException("No se encontro la ciudad: " + city,
                    HttpStatus.NOT_FOUND, e);
        } catch (HttpClientErrorException.Unauthorized e) {
            log.error("API key invalida o no autorizada");
            throw new WeatherServiceException(
                    "No fue posible autenticar con el proveedor del clima",
                    HttpStatus.SERVICE_UNAVAILABLE, e);
        } catch (HttpClientErrorException e) {
            throw new WeatherServiceException(
                    "Solicitud invalida al consultar el clima de " + city,
                    HttpStatus.BAD_REQUEST, e);
        } catch (HttpServerErrorException e) {
            throw new WeatherServiceException(
                    "El proveedor del clima no esta disponible en este momento",
                    HttpStatus.BAD_GATEWAY, e);
        } catch (ResourceAccessException e) {
            // Timeout o problema de red/DNS
            log.warn("Timeout o error de red al consultar el clima de {}: {}", city, e.getMessage());
            throw new WeatherServiceException(
                    "No fue posible contactar al servicio del clima (timeout o red)",
                    HttpStatus.GATEWAY_TIMEOUT, e);
        } catch (RestClientException e) {
            log.error("Error inesperado consultando el clima de {}", city, e);
            throw new WeatherServiceException(
                    "Ocurrio un error inesperado al obtener el clima",
                    HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }

    /**
     * Obtiene el clima de varias ciudades a la vez. Si alguna ciudad falla,
     * no se aborta la peticion completa: se registra el error para esa
     * ciudad puntual y se continua con las demas (tolerancia a fallos
     * parciales, util para dashboards con varias ciudades).
     */
    public Map<String, Object> getWeatherForCities(List<String> cities) {
        Map<String, Object> results = new LinkedHashMap<>();

        for (String city : cities) {
            try {
                results.put(city, getWeatherByCity(city));
            } catch (WeatherServiceException e) {
                results.put(city, Map.of("error", e.getMessage()));
            }
        }

        return results;
    }

    private WeatherData mapToWeatherData(OpenWeatherMapResponse response) {
        String description = (response.getWeather() != null && !response.getWeather().isEmpty())
                ? response.getWeather().get(0).getDescription()
                : "sin descripcion";

        String country = (response.getSys() != null) ? response.getSys().getCountry() : "N/A";

        return new WeatherData(
                response.getName(),
                country,
                response.getMain().getTemp(),
                response.getMain().getFeels_like(),
                response.getMain().getHumidity(),
                description
        );
    }
}
