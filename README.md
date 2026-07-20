# System Discovery Network (SDN)

A high-performance, multi-layered Spring Boot registry and analytics application that enables systems (microservices, external integrations) to register profiles and capabilities, dynamically discover neighboring systems, calculate capability compatibility scores using a multi-factor algorithm, and actively monitor health states.

---

## Technical Features

1. **Clean Architecture**: Structured in distinct layers (`entity`, `repository`, `security`, `algorithm`, `service`, `controller`, `websocket`).
2. **Dynamic Matching Algorithm (CDA)**: Evaluates suitability based on matching transport protocols, HTTP route shapes, security schemes, and payload schemas.
3. **Active Health Audits**: Scheduled background jobs query system endpoints, capture latency, log history, and publish alerts.
4. **Real-time Event Streaming**: Uses STOMP over WebSockets to broadcast health status, notifications, and discovery actions.
5. **Secure Authentication**: Stateless token authorization via Spring Security 6.x and JWT.
6. **Self-Documented API**: Integrated OpenAPI/Swagger interface with global auth header settings.

---

## How to Build and Run

### Prerequisites
- **Java 21 JDK**
- **Maven 3.6+** or Docker

### Run with Maven
1. Compile and run the application locally:
   ```bash
   mvn spring-boot:run
   ```
2. The application will start on port `8080`.
3. Open the **H2 Console** at [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:sdndb`, Username: `sa`, Password: empty).
4. Open the **Swagger API Docs** at [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) to interact with the endpoints.

### Run with Docker Compose
1. Compile and deploy the application using the Docker configurations:
   ```bash
   docker-compose -f docker/docker-compose.yml up --build
   ```
2. Access the endpoints at `http://localhost:8080`.

---

## Testing & Code Coverage

Run the JUnit unit and integration test suite and generate JaCoCo code coverage reports:
```bash
mvn clean test
```

After compilation and execution completes, you can view the HTML coverage report locally at:
`target/site/jacoco/index.html`

---

## API Summary

- **Authentication**:
  - `POST /api/auth/register` - Create developer/operator user.
  - `POST /api/auth/login` - Obtain JWT Token.
- **System Profile Registry**:
  - `POST /api/systems` - Register system and nested endpoint capabilities.
  - `GET /api/systems` - Get registered profiles (filterable by category).
  - `GET /api/systems/{id}` - Fetch system metadata details.
  - `DELETE /api/systems/{id}` - Deregister profile.
- **System Discovery & Search**:
  - `GET /api/discovery/search` - Look up systems by category and dynamically compute compatibility scores.
  - `GET /api/discovery/logs` - Fetch discovery audit trail.
- **Compatibility Scoring & Integration Recommendations**:
  - `POST /api/compatibility/check` - Run detailed alignment comparisons between two systems.
  - `GET /api/compatibility/system/{systemId}` - Fetch system's compatibility scores.
  - `POST /api/recommendations/compare` - Retrieve connection adapter action items.
  - `GET /api/recommendations/system/{systemId}` - Fetch ranked recommendations for a system.
- **Monitoring & Dashboard Metrics**:
  - `GET /api/monitoring/history` - Fetch history of pings.
  - `POST /api/monitoring/check/{systemId}` - Force health check validation.
  - `GET /api/dashboard/stats` - Fetch overall registry stats.

### WebSocket Topics
Clients can connect to `/ws-sdn` using STOMP and subscribe to:
- `/topic/notifications` - Real-time registration / audit alerts.
- `/topic/discovery` - Discovery search event summaries.
- `/topic/monitoring` - Live system health state changes.