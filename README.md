# Trazza Web Service (`trazza-webservice`)

## Overview
Trazza is a logistics platform by **NexusLibre** that connects **carriers** who drive back empty after a delivery with **merchants** (MSMEs and entrepreneurs) who need to ship goods inside Metropolitan Lima.

This repository is the RESTful back-end of Trazza: a **Spring Boot 4 + Java 21** application organized with Domain-Driven Design (DDD). It persists data in **MySQL**, exposes the API under `/api/v1` and documents it with **OpenAPI (springdoc)**. The [Trazza web application](https://github.com/NexusLibre-1ASI0729-2620-16692/Trazza-webApp) consumes it.

## Features
- Sign up, sign in, JWT access tokens with refresh token rotation and sign out.
- Encrypted personal data, simulated RENIEC identity check, carrier and merchant roles, fleet (trucks and drivers) and saved addresses.
- Return routes and shipment requests with suggestions, searches by place and time, single offers and a temporary chat with read marks.
- Trips from pick-up to delivery and confirmation, GPS tracking points from the phone or an IoT device, deviation alerts, incidents with evidence.
- 20 simulated IoT devices (`SIM-IOT-001` to `SIM-IOT-020`) seeded at startup when the stock is empty.
- Plans and per-truck subscriptions with simulated payments, freight settlements and cancellation compensations.
- Post-trip ratings, reputation summaries and loyalty points with redemptions.
- RFC 9457 problem details translated to `en-US` (default) and `es-419` through `Accept-Language`.
- Public health check at `/api/v1/health`.

## Bounded contexts

| Bounded context | Package | Main aggregates |
|:--|:--|:--|
| IAM & Profiles | `iam` | `User`, `CarrierProfile`, `MerchantProfile`, `IdentityVerification`, `Vehicle`, `Driver`, `SavedAddress` |
| Matchmaking & Routing | `matchmaking` | `ReturnRoute`, `ShipmentRequest`, `MatchProposal`, `Message` |
| Service Execution & Monitoring | `execution` | `Trip`, `TrackingPoint`, `DeviationAlert`, `Incident`, `IotDevice` |
| Payment & Billing | `billing` | `Plan`, `Subscription`, `FreightSettlement`, `CancellationCompensation` |
| Loyalty & Reputation | `reputation` | `Rating`, `LoyaltyPointEntry` |
| Shared Kernel | `shared` | `Result`, `CommandError`, `Money`, `GeoLocation`, web and OpenAPI configuration |

Each bounded context is split into `domain`, `application`, `infrastructure` and `interfaces` (REST controllers, resources and assemblers, plus the ACL facades other contexts use).

## Requirements
- Java 21
- MySQL 8 or later, with the schema of `infra/trazza-db-setup.sql`
- Maven Wrapper (`./mvnw`), included

## Configuration
The application reads these environment variables (see `src/main/resources/application.yaml`):

| Variable | Use | Default |
|:--|:--|:--|
| `PORT` | HTTP port | `8080` |
| `DB_URL` | JDBC URL of the MySQL database | `jdbc:mysql://localhost:3306/trazza_database` |
| `DB_USERNAME` / `DB_PASSWORD` | Database credentials | `root` / empty |
| `TOKEN_SECRET` | Secret used to sign the JWT access tokens | required |
| `PERSONAL_DATA_ENCRYPTION_KEY` | AES key for the personal data | required |
| `PERSONAL_DATA_HASH_KEY` | Key for the searchable hashes of the personal data | required |
| `CORS_ALLOWED_ORIGINS` | Comma-separated origins of the web application | `*` |

Keep the values in a local `.env` file that is not committed.

## Run locally
```bash
set -a; source .env; set +a
./mvnw spring-boot:run
```

- API: `http://localhost:8080/api/v1`
- Health: `http://localhost:8080/api/v1/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI document: `http://localhost:8080/v3/api-docs`

## Tests
```bash
./mvnw test
```

The unit tests cover domain rules (trips, billing, matching schedule, geolocation), the IoT device seeding, the health check, the locale resolution and the query parameter parsing. `TrazzaWebserviceApplicationTests` loads the whole context and needs the database.

## Tools
- `tools/gps-simulator`: static page that sends GPS points to a trip as the carrier's phone or the IoT device. See its README.

## Git workflow
The repository follows GitFlow: `main` holds the releases, `develop` the integrated work, and each change lives in a `feature/*` branch merged into `develop`. Commits follow Conventional Commits.

## License
Academic project of the Open Source Application Development course (UPC, 2026-20) by NexusLibre.
