package com.example.weatherapp.controller;

import com.example.weatherapp.model.WeatherData;
import com.example.weatherapp.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Expone el clima como API REST.
 *
 * Endpoints:
 *  GET /api/weather/{city}          -> clima de una sola ciudad
 *  GET /api/weather?cities=a,b,c    -> clima de varias ciudades (avanzado)
 */
@RestController
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/api/weather/{city}")
    public ResponseEntity<WeatherData> getWeather(@PathVariable String city) {
        WeatherData data = weatherService.getWeatherByCity(city);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/api/weather")
    public ResponseEntity<Map<String, Object>> getWeatherForMultipleCities(
            @RequestParam String cities) {
        List<String> cityList = Arrays.stream(cities.split(","))
                .map(String::trim)
                .filter(c -> !c.isEmpty())
                .toList();

        Map<String, Object> results = weatherService.getWeatherForCities(cityList);
        return ResponseEntity.ok(results);
    }
}
