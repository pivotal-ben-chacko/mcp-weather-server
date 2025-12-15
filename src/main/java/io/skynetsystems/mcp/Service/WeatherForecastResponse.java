package io.skynetsystems.mcp.Service;

public record WeatherForecastResponse(
    String locationDescription,
    String detailedForecast
    // You could add fields for windSpeed, temperatureUnit, etc., if needed later
) {}