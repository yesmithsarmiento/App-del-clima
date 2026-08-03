package com.example.weatherapp.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepcion propia de la aplicacion para representar cualquier fallo al
 * obtener datos del clima: ciudad no encontrada, API key invalida,
 * error de red, timeout, respuesta inesperada, etc.
 *
 * Encapsular el error en una excepcion propia (en lugar de propagar la
 * excepcion cruda de RestTemplate) evita filtrar detalles internos del
 * proveedor externo hacia el cliente de nuestra API (buena practica de
 * manejo de errores y de seguridad: no exponer stack traces ni URLs
 * internas al usuario final).
 */
public class WeatherServiceException extends RuntimeException {

    private final HttpStatus status;

    public WeatherServiceException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public WeatherServiceException(String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
