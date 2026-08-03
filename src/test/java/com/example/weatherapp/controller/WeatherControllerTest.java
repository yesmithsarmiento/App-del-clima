package com.example.weatherapp.controller;

import com.example.weatherapp.exception.WeatherServiceException;
import com.example.weatherapp.model.WeatherData;
import com.example.weatherapp.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba a nivel de capa web: verifica que el controlador devuelve el
 * codigo HTTP y el JSON esperados, tanto en el caso exitoso como cuando
 * el servicio lanza un error (verificando el GlobalExceptionHandler).
 */
@WebMvcTest(WeatherController.class)
class WeatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WeatherService weatherService;

    @Test
    void deberiaDevolver200YElJsonDelClima() throws Exception {
        WeatherData data = new WeatherData("Bogota", "CO", 18.0, 17.5, 70, "nublado");
        when(weatherService.getWeatherByCity(eq("Bogota"))).thenReturn(data);

        mockMvc.perform(get("/api/weather/Bogota"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Bogota"))
                .andExpect(jsonPath("$.temperature").value(18.0));
    }

    @Test
    void deberiaDevolver404CuandoLaCiudadNoExiste() throws Exception {
        when(weatherService.getWeatherByCity(eq("CiudadInventada")))
                .thenThrow(new WeatherServiceException("No se encontro la ciudad: CiudadInventada",
                        HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/weather/CiudadInventada"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No se encontro la ciudad: CiudadInventada"));
    }
}
