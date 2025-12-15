package io.skynetsystems.mcp.Service;

public record WeatherAlertsResponse(
    String eventType,
    String affectedArea,
    String description,
    String severity
) {}
