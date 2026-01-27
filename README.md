# Rider Tracking Service

A small Spring Boot service that simulates rider tracking for a logistics platform. It supports trip creation, location updates, tracking state retrieval, and trip completion using in-memory storage.

## Quick start

- Run the app:
  - `./mvnw spring-boot:run`
- Run tests:
  - `./mvnw test`

The service listens on `http://localhost:8080` by default.
Swagger UI is available at `http://localhost:8080/swagger-ui/index.html` after startup.

## API

### Create trip
`POST /trips`

Request:
```json
{
  "startLat": 37.7749,
  "startLng": -122.4194,
  "endLat": 37.7849,
  "endLng": -122.4094
}
```

### Update location
`POST /trips/{tripId}/locations`

Request:
```json
{
  "latitude": 37.7790,
  "longitude": -122.4140
}
```

### Get tracking state
`GET /trips/{tripId}`

### Complete trip
`POST /trips/{tripId}/complete`

Request:
```json
{
  "proofCode": "123456"
}
```

## Assumptions

- Distance traveled is the sum of straight-line distances (Haversine) between consecutive location updates.
- ETA is computed from the remaining straight-line distance to the destination divided by an average speed.
- Average speed defaults to 30 km/h when there is insufficient timing data; otherwise it uses total distance divided by elapsed time between the first and latest update.
- Once a trip is completed, further updates or completion attempts return HTTP 409.
- A proof-of-delivery (POD) code is generated at trip creation and must be supplied to complete the trip. The code is returned in the trip response to keep the demo simple.
- Data is stored in-memory only; restarting the service resets all trips.

## Key decisions

- Simple in-memory storage via `ConcurrentHashMap` and synchronized trip updates for thread safety.
- Manual request validation to avoid extra dependencies.
- Clear error mapping with an API error response and HTTP status codes.
- Dependency validation rule: trip completion requires the POD code. This models a common logistics check (delivery confirmation) without adding additional lifecycle states; it keeps the API small while enforcing a real-world dependency.

## What I would improve with more time

- Add persistence and an indexable trip store (e.g., database) plus pagination for listing trips.
- Add richer validation and schema documentation (OpenAPI).
- Improve ETA by incorporating timestamps per update, road-network routing, and smoothing.
- Add more tests for edge cases (out-of-order updates, idempotency, concurrency).
