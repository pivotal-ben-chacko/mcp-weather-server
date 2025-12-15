# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot application implementing a Model Context Protocol (MCP) server using Spring AI. The project uses:
- Spring Boot 3.5.9-SNAPSHOT
- Spring AI 1.1.2 with MCP Server WebMVC starter
- Java 17
- Maven build system

## Build and Development Commands

### Building the project
```bash
./mvnw clean install
```

### Running the application
```bash
./mvnw spring-boot:run
```

### Running tests
```bash
./mvnw test
```

### Running a single test class
```bash
./mvnw test -Dtest=McpApplicationTests
```

### Running a specific test method
```bash
./mvnw test -Dtest=McpApplicationTests#contextLoads
```

### Creating a JAR package
```bash
./mvnw package
```

### Running as an MCP Server
```bash
# Run the JAR file
java -jar target/mcp-0.0.1-SNAPSHOT.jar

# The server will start on port 8080 by default
# MCP endpoints are exposed over HTTP using SSE protocol
```

### Connecting with Claude Code CLI

Add the MCP server using HTTP transport:
```bash
claude mcp add --transport http weather-server http://localhost:8080/sse
```

Verify the connection:
```bash
claude mcp list
```

Remove the server if needed:
```bash
claude mcp remove weather-server
```

### Connecting with Claude Desktop

**Option 1: HTTP/SSE Transport** (requires the server to be running separately)

Add to your Claude Desktop config file (`~/Library/Application Support/Claude/claude_desktop_config.json` on macOS):
```json
{
  "mcpServers": {
    "weather-server": {
      "transport": {
        "type": "http",
        "url": "http://localhost:8080/sse"
      }
    }
  }
}
```

Then start the server separately:
```bash
./mvnw spring-boot:run
```

**Option 2: STDIO Transport** (Claude Desktop manages the server process)

Add to your Claude Desktop config file:
```json
{
  "mcpServers": {
    "spring-ai-mcp-weather": {
      "command": "java",
      "args": [
        "-Dspring.ai.mcp.server.stdio=true",
        "-Dspring.main.web-application-type=none",
        "-jar",
        "/absolute/path/to/mcp-0.0.1-SNAPSHOT.jar"
      ]
    }
  }
}
```

**Important**: Replace `/absolute/path/to/` with the full path to your JAR file.

## Architecture

### Package Structure
- Main package: `io.skynetsystems.mcp`
- Main application class: `McpApplication.java` - Standard Spring Boot application entry point
- Application name configured in `application.properties`: `mcp`

### MCP Server Implementation
The application uses the `spring-ai-starter-mcp-server-webmvc` dependency to implement an MCP server. This starter provides:
- WebMVC-based MCP server endpoints
- Integration with Spring AI framework
- RESTful API capabilities through Spring Web

### Tool Registration Pattern
MCP tools are registered using Spring AI's annotation-based approach:
1. Services are annotated with `@Service` and contain methods annotated with `@Tool`
2. Tool methods use `@ToolParam` to provide parameter descriptions for the MCP protocol
3. The main application class (`McpApplication.java`) registers tools via `@Bean` methods that return `ToolCallbackProvider` instances
4. Use `MethodToolCallbackProvider.builder().toolObjects(service).build()` to auto-discover `@Tool` methods

Example from `WeatherService.java:22-32`:
```java
@Tool(description = "Get weather forecast for a specific latitude/longitude")
public String getWeatherForecastByLocation(double latitude, double longitude) {
    return "Weather forecast for location: " + latitude + ", " + longitude;
}
```

Registration in `McpApplication.java:17-20`:
```java
@Bean
public ToolCallbackProvider weatherTools(WeatherService weatherService) {
    return MethodToolCallbackProvider.builder().toolObjects(weatherService).build();
}
```

### Source Layout
- `src/main/java/io/skynetsystems/mcp/` - Application source code
  - `McpApplication.java` - Main entry point with tool registration
  - `Service/` - Service classes containing MCP tool implementations
- `src/main/resources/` - Configuration files and static resources
  - `application.properties` - Spring Boot configuration (banner disabled, custom logging)
- `src/test/java/` - Test code

## MCP Server Configuration

The server is configured in `application.properties` with the following MCP-specific settings:
- `spring.ai.mcp.server.protocol=SSE` - Uses Server-Sent Events for real-time communication
- `spring.ai.mcp.server.type=SYNC` - Synchronous request handling
- `spring.ai.mcp.server.name` - Server identification for MCP clients

Alternative protocols available:
- `SSE` (default) - Server-Sent Events for real-time updates
- `STREAMABLE` - HTTP POST/GET with optional SSE streaming
- `STATELESS` - Cloud-native, stateless HTTP requests

## Dependencies

The project uses Spring Snapshot repositories for accessing Spring Boot 3.5.9-SNAPSHOT and related dependencies. Ensure Maven can access `https://repo.spring.io/snapshot` when building.
