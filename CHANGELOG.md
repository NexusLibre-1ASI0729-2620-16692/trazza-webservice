# Changelog

All notable changes to the Trazza web service are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.1.1] - 2026-12-02

### Fixed
- Missing or malformed query parameters now return `400 Bad Request` instead of `500` (for example in `GET /api/v1/return-routes/search`).

## [1.1.0] - 2026-12-02

### Added
- 20 simulated IoT devices (`SIM-IOT-001` to `SIM-IOT-020`) are seeded at startup when the `iot_devices` table is empty, so plans with IoT monitoring can be subscribed.
- Public health check at `GET /api/v1/health` that reports the database status.
- Return routes: `GET /mine`, `GET /search` for merchants (pick-up, delivery and pick-up window) and `GET /{routeId}/proposals`.
- Shipment requests: `GET /mine`, `GET /search` for carriers (origin, destination and departure), `GET /{shipmentId}` and `GET /{shipmentId}/proposals`.
- Match proposals: `POST /{proposalId}/messages/read` marks the other participant's messages as read.
- GPS simulator (`tools/gps-simulator`) that sends points as the carrier's phone (`PHONE`) or the simulated IoT device (`IOT`).
- README and this changelog.

### Changed
- Supported cultures are `en-US` (default) and `es-419`; `en`, `es` and `es-PE` are still accepted.

## [1.0.1] - 2026-11-14

### Fixed
- IAM uses the Jackson 3 object mapper.

## [1.0.0] - 2026-11-14

### Added
- IAM & Profiles, Matchmaking & Routing, Service Execution & Monitoring, Payment & Billing and Loyalty & Reputation bounded contexts with their REST API under `/api/v1`.
- Shared kernel with `Result`, `CommandError`, `Money`, `GeoLocation`, problem details in English and Spanish, CORS and OpenAPI configuration.
