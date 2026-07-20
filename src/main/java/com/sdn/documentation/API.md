# System Discovery Network (SDN) REST API Documentation

All endpoints return a standardized `ApiResponse` JSON wrapper:
```json
{
  "success": true,
  "message": "Descriptive message",
  "data": { ... }
}
```

## Authentication (`/api/auth`)

### 1. Register User
- **Method**: `POST`
- **Path**: `/api/auth/register`
- **Payload**:
  ```json
  {
    "username": "developer",
    "password": "password",
    "role": "DEVELOPER"
  }
  ```
- **Response**: Returns standard JWT authentication token.

### 2. Login User
- **Method**: `POST`
- **Path**: `/api/auth/login`
- **Payload**:
  ```json
  {
    "username": "developer",
    "password": "password"
  }
  ```

---

## System Management (`/api/systems`)
*Requires JWT Bearer authentication: `Authorization: Bearer <token>`*

### 1. Register System Profile
- **Method**: `POST`
- **Path**: `/api/systems`
- **Payload**:
  ```json
  {
    "name": "PaymentGateway",
    "description": "Processes online credit card transactions",
    "category": "Payment",
    "version": "1.0.0",
    "endpointUrl": "http://localhost:8081",
    "capabilities": [
      {
        "name": "Process Payment",
        "type": "REST",
        "protocol": "HTTPS",
        "dataFormat": "JSON",
        "endpointPath": "/api/v1/payments",
        "requestMethod": "POST",
        "schemaDefinition": "{\"input\":{\"amount\":\"number\",\"currency\":\"string\"},\"output\":{\"transactionId\":\"string\",\"status\":\"string\"}}",
        "securityType": "API_KEY"
      }
    ]
  }
  ```

### 2. List Systems
- **Method**: `GET`
- **Path**: `/api/systems`
- **Query Parameters**: `category` (optional)

### 3. Get System Details
- **Method**: `GET`
- **Path**: `/api/systems/{id}`

### 4. Delete System Profile
- **Method**: `DELETE`
- **Path**: `/api/systems/{id}`

---

## Discovery Services (`/api/discovery`)
*Requires JWT Bearer authentication*

### 1. Capability Search
- **Method**: `GET`
- **Path**: `/api/discovery/search`
- **Query Parameters**:
  - `systemId` (optional, source system evaluating compatibility)
  - `category` (required, candidate category)

### 2. Get Query Search History
- **Method**: `GET`
- **Path**: `/api/discovery/logs`

---

## Compatibility Operations (`/api/compatibility`)
*Requires JWT Bearer authentication*

### 1. Run Dynamic Compatibility Match
- **Method**: `POST`
- **Path**: `/api/compatibility/check`
- **Query Parameters**: `sourceId` (required), `targetId` (required)

### 2. Get Compatibility Matrix for System
- **Method**: `GET`
- **Path**: `/api/compatibility/system/{systemId}`

---

## Recommendation Engine (`/api/recommendations`)
*Requires JWT Bearer authentication*

### 1. Compare Suitability & Generate Adapter Guide
- **Method**: `POST`
- **Path**: `/api/recommendations/compare`
- **Query Parameters**: `sourceId` (required), `targetId` (required)

### 2. Get Ranked Recommendations for System
- **Method**: `GET`
- **Path**: `/api/recommendations/system/{systemId}`

---

## Health Monitoring (`/api/monitoring`)
*Requires JWT Bearer authentication*

### 1. Get Health Audit logs
- **Method**: `GET`
- **Path**: `/api/monitoring/history`

### 2. Force Status Check
- **Method**: `POST`
- **Path**: `/api/monitoring/check/{systemId}`

---

## Dashboard Analytics (`/api/dashboard`)
*Requires JWT Bearer authentication*

### 1. Fetch Aggregated Metrics
- **Method**: `GET`
- **Path**: `/api/dashboard/stats`

---

## WebSockets
- **STOMP Endpoint**: `/ws-sdn`
- **Inbound message mapping**: `/app/discovery/ping`, `/app/monitoring/ping`
- **Subscriptions topics**:
  - `/topic/notifications`: Receives real-time user notification alerts.
  - `/topic/discovery`: Receives logs when system profiles execute searches.
  - `/topic/monitoring`: Receives status payloads when system health checks complete.
