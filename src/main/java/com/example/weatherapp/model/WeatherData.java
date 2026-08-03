package com.example.weatherapp.model;

/**
 * Representa la informacion meteorologica de una ciudad, ya simplificada
 * para el consumo de nuestro propio API (no es el JSON crudo del proveedor
 * externo, sino un modelo propio y estable para nuestros clientes).
 */
public class WeatherData {

    private String city;
    private String country;
    private double temperature;      // en grados Celsius
    private double feelsLike;        // sensacion termica en grados Celsius
    private int humidity;            // porcentaje
    private String description;      // ej: "cielo despejado"

    public WeatherData() {
    }

    public WeatherData(String city, String country, double temperature,
                        double feelsLike, int humidity, String description) {
        this.city = city;
        this.country = country;
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.humidity = humidity;
        this.description = description;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getFeelsLike() {
        return feelsLike;
    }

    public void setFeelsLike(double feelsLike) {
        this.feelsLike = feelsLike;
    }

    public int getHumidity() {
        return humidity;
    }

    public void setHumidity(int humidity) {
        this.humidity = humidity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "WeatherData{" +
                "city='" + city + '\'' +
                ", country='" + country + '\'' +
                ", temperature=" + temperature +
                ", feelsLike=" + feelsLike +
                ", humidity=" + humidity +
                ", description='" + description + '\'' +
                '}';
    }
}
