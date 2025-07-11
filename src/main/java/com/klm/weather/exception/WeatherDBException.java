package com.klm.weather.exception;

public class WeatherDBException extends RuntimeException {
    public WeatherDBException(String message) {
        super(message);
    }

    public WeatherDBException(String message, Throwable cause) {
        super(message, cause);
    }
}
