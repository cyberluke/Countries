# Countries Routing Service

REST service that finds a land route between two countries using shared borders.

Prerequisites:

- Java 17+
- Maven 3.9+
- Internet access on application startup

Build:

```bash
mvn clean verify
```

Run:

```bash
mvn spring-boot:run
```

Example request:

```bash
curl http://localhost:8080/routing/CZE/ITA
```

Example response:

```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

Error example:

```bash
curl -i http://localhost:8080/routing/CZE/USA
```

The service returns `400 Bad Request` when no land route exists, when a country code is malformed, or when either country is unknown.

Design notes:

- Countries are modeled as a graph where each country is a vertex and each border is an edge.
- BFS finds a shortest route in `O(V + E)`.
- Country data is loaded once at startup from the configured dataset URL.
- Tests use local fixtures and do not require network access.
