# System Discovery Network (SDN) Architecture

This document details the architectural layout, modules, and data pipelines of the System Discovery Network (SDN).

## Conceptual Architecture

The SDN functions as a central registry and analytics engine for systems (microservices, platforms, external APIs). It maps system endpoints, profiles, and capabilities, providing automated discovery, compatibility checks, and active health monitoring.

```mermaid
graph TD
    Client[Web UI / API Client] -->|HTTP REST| API[Spring Boot REST Controller]
    Client -->|STOMP WS| WS[WebSocket Endpoint]
    
    API --> Security[Spring Security JWT Filter]
    Security --> Controller[Controllers]
    
    Controller --> Service[Services]
    Service --> Algorithm[CDA Matching Algorithm]
    Service --> Repo[JPA Repositories]
    
    Repo --> DB[(H2 In-Memory DB)]
    
    Service -->|Broadcast| WS
    Scheduler[Scheduled Health Checker] -->|Ping| TargetServices[External Registered Endpoints]
    Scheduler -->|Status updates| WS
```

## Layers and Components

1. **Entity Layer (`com.sdn.entity`)**:
   - JPA-annotated models representing users, systems, capabilities, scores, history, and notifications.
2. **Repository Layer (`com.sdn.repository`)**:
   - Spring Data JPA repositories interfacing with H2 to perform CRUD operations and complex queries (e.g. custom counting queries, history pagination).
3. **Security Layer (`com.sdn.security`)**:
   - JWT stateless validation filter (`JwtFilter`), token helper (`JwtService`), and standard Spring Security filter configurations allowing swagger, h2, and websockets to load unauthenticated.
4. **Service Layer (`com.sdn.service`)**:
   - Orchestrates the transactional business logic. Includes specialized services: `AuthService`, `SystemProfileService`, `DiscoveryService`, `CompatibilityService`, `RecommendationService`, `MonitoringService`, `NotificationService`, and `DashboardService`.
5. **Algorithm Layer (`com.sdn.algorithm`)**:
   - High-performance, multi-factor scoring matching module. Composed of specialized sub-matchers evaluating protocols, HTTP paths, JSON payload schemas, and security keys.
6. **Controller Layer (`com.sdn.controller`)**:
   - RESTful endpoints exposing JSON outputs wrapped in generic `ApiResponse` models.
7. **WebSocket Broker (`com.sdn.websocket` / `com.sdn.config`)**:
   - STOMP-based WebSocket pipelines for real-time notification push and status synchronization.

## Asynchronous and Real-time Flows

- **Scheduled Audits**: A background thread runs health checks against all registered systems every 60 seconds.
- **Real-time Synchronization**: Status deviations or discovery actions immediately push STOMP payloads to WebSocket topics (`/topic/monitoring`, `/topic/discovery`, `/topic/notifications`).
