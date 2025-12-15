# MCP Weather Server

A Spring Boot application implementing a Model Context Protocol (MCP) server using Spring AI. This server provides weather forecast tools that can be used by MCP clients like Claude Desktop and Claude Code CLI.

## Features

- **Weather Forecast Tools**: Expose weather-related tools via the MCP protocol
- **Multiple Transport Options**: Supports both HTTP/SSE and STDIO transports
- **Spring AI Integration**: Built on Spring AI 1.1.2 with MCP Server WebMVC starter
- **Modern Stack**: Spring Boot 3.5.9-SNAPSHOT with Java 17

## Prerequisites

- Java 17 or higher
- Maven 3.6+ (or use the included Maven wrapper)

## Quick Start

### Build the Project

```bash
./mvnw clean install
```

### Run the Application

```bash
./mvnw spring-boot:run
```

The server will start on port 8080 by default with MCP endpoints exposed over HTTP using the SSE protocol.

### Run Tests

```bash
./mvnw test
```

### Create a JAR Package

```bash
./mvnw package
```

Then run the JAR:

```bash
java -jar target/mcp-0.0.1-SNAPSHOT.jar
```

## Connecting to MCP Clients

### Option 1: Claude Code CLI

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

### Option 2: Claude Desktop (HTTP/SSE Transport)

This option requires the server to be running separately.

1. Start the server:
   ```bash
   ./mvnw spring-boot:run
   ```

2. Add to your Claude Desktop config file (`~/Library/Application Support/Claude/claude_desktop_config.json` on macOS):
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

3. Restart Claude Desktop

### Option 3: Claude Desktop (STDIO Transport)

This option allows Claude Desktop to manage the server process.

1. Build the JAR file:
   ```bash
   ./mvnw package
   ```

2. Add to your Claude Desktop config file:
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

3. Restart Claude Desktop

## Architecture

### Technology Stack

- **Spring Boot 3.5.9-SNAPSHOT**: Modern Java application framework
- **Spring AI 1.1.2**: AI integration framework with MCP support
- **Java 17**: Programming language
- **Maven**: Build and dependency management

### Project Structure

```
mcp/
├── src/main/java/io/skynetsystems/mcp/
│   ├── McpApplication.java           # Main entry point with tool registration
│   └── Service/
│       ├── WeatherService.java       # Weather tool implementations
│       ├── WeatherForecastResponse.java
│       └── WeatherAlertsResponse.java
├── src/main/resources/
│   └── application.properties        # Spring Boot configuration
├── src/test/java/                    # Test code
├── pom.xml                           # Maven configuration
└── CLAUDE.md                         # Development guidelines
```

### How MCP Tools Work

MCP tools are registered using Spring AI's annotation-based approach:

1. Services are annotated with `@Service` and contain methods annotated with `@Tool`
2. Tool methods use `@ToolParam` to provide parameter descriptions
3. The main application registers tools via `@Bean` methods that return `ToolCallbackProvider` instances

Example from `WeatherService.java`:

```java
@Tool(description = "Get weather forecast for a specific latitude/longitude")
public String getWeatherForecastByLocation(double latitude, double longitude) {
    return "Weather forecast for location: " + latitude + ", " + longitude;
}
```

Registration in `McpApplication.java`:

```java
@Bean
public ToolCallbackProvider weatherTools(WeatherService weatherService) {
    return MethodToolCallbackProvider.builder().toolObjects(weatherService).build();
}
```

## Configuration

The server is configured in `application.properties`:

- `spring.ai.mcp.server.protocol=SSE` - Uses Server-Sent Events for real-time communication
- `spring.ai.mcp.server.type=SYNC` - Synchronous request handling
- `spring.ai.mcp.server.name` - Server identification for MCP clients

### Available Protocol Options

- **SSE** (default): Server-Sent Events for real-time updates
- **STREAMABLE**: HTTP POST/GET with optional SSE streaming
- **STATELESS**: Cloud-native, stateless HTTP requests

## Development

### Adding New Tools

1. Create a new service class or add to `WeatherService.java`
2. Annotate methods with `@Tool` and parameters with `@ToolParam`
3. Register the service in `McpApplication.java` as a `ToolCallbackProvider` bean

### Running Specific Tests

Run a single test class:
```bash
./mvnw test -Dtest=McpApplicationTests
```

Run a specific test method:
```bash
./mvnw test -Dtest=McpApplicationTests#contextLoads
```

## Dependencies

The project uses Spring Snapshot repositories for accessing Spring Boot 3.5.9-SNAPSHOT and related dependencies. Ensure Maven can access `https://repo.spring.io/snapshot` when building.

## License

This project is open source and available under standard licensing terms.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.
