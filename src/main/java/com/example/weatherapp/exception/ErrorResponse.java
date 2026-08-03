package com.example.weatherapp.exception;

import java.time.Instant;

/**
 * Cuerpo estandar de respuesta cuando ocurre un error, para que el
 * cliente de la API siempre reciba un formato JSON predecible en vez
 * de un stack trace o mensaje sin estructura.
 */
public class ErrorResponse {

    private final Instant timestamp = Instant.now();
    private final int status;
    private final String message;

    public ErrorResponse(int status, String message) {
        this.status = status;
        this.message = message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
