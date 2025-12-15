package io.skynetsystems.mcp.Service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

@Service
public class WeatherService {

	private final RestClient restClient;

	public WeatherService() {
		this.restClient = RestClient.builder()
			.baseUrl("https://api.weather.gov")
			.defaultHeader("Accept", "application/geo+json")
			.defaultHeader("User-Agent", "WeatherApiClient/1.0 (your@email.com)")
			.build();
	}

  @Tool(description = "Get weather forecast for a specific latitude/longitude")
  public WeatherForecastResponse getWeatherForecastByLocation(
      double latitude,   // Latitude coordinate
      double longitude   // Longitude coordinate
  ) {
        // STEP A: Get the specific forecast grid points URL from the NWS API
        String pointsUrl = String.format("/points/%f,%f", latitude, longitude);
        JsonNode pointsResponse = restClient.get()
            .uri(pointsUrl)
            .retrieve()
            .body(JsonNode.class);
        
        // Extract the forecast URI from the response JSON
        String forecastUrl = pointsResponse.at("/properties/forecast").asText();
 
        // STEP B: Fetch the actual hourly forecast data using the new URL
        JsonNode forecastResponse = restClient.get()
            .uri(forecastUrl)
            .retrieve()
            .body(JsonNode.class);

        // STEP C: Parse the data we want from the complex JSON into our clean record
        String location = forecastResponse.at("/properties/periods/0/name").asText();
        String detail = forecastResponse.at("/properties/periods/0/detailedForecast").asText();

        // Return the structured Java object
        return new WeatherForecastResponse(location, detail);
  }

  @Tool(description = "Get weather alerts for a US state")
  public WeatherAlertsResponse getAlerts(
      @ToolParam(description = "Two-letter US state code (e.g. CA, NY)") String state
  ) {
         // This is a simplified example for the alerts API structure
        String alertsUrl = "/alerts/active?area=" + state;

        JsonNode alertsResponse = restClient.get()
            .uri(alertsUrl)
            .retrieve()
            .body(JsonNode.class);
        
        // Extracting data from the first active alert found
        JsonNode firstAlert = alertsResponse.at("/features/0/properties");

        String event = firstAlert.at("/event").asText("No active alerts");
        String area = firstAlert.at("/areaDesc").asText();
        String description = firstAlert.at("/description").asText();
        String severity = firstAlert.at("/severity").asText();

        return new WeatherAlertsResponse(event, area, description, severity);
  }

  // ......
}