# order-service

[![CI/CD](https://github.com/samirsahoo/fifteen-factor-order-service/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/samirsahoo/fifteen-factor-order-service/actions/workflows/ci-cd.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://adoptium.net/temurin/releases/?version=17)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-6DB33F.svg)](https://spring.io/projects/spring-boot)

A runnable companion to [*15-Factor Methodology for Cloud Native
Applications*](https://medium.com/@sahoo.samir/15-factor-methodology-for-cloud-native-applications-6660a0f5e72d)
— one order-management service where every one of the 15 factors is a line
of code you can point at, not a paragraph you have to take on faith.

It's deliberately a single service rather than fifteen toy snippets: real
factors interact (config drives which backing services get attached,
disposability depends on statelessness, telemetry only matters once there's
concurrency to observe), and a paragraph-per-factor demo can't show that.

**[Read the one-page blueprint &rarr;](https://samirsahoo.github.io/fifteen-factor-order-service/blueprint.html)** —
the same material as a visual field reference: the schematic, every factor's
location, and the profile-by-profile table of what each backing service
actually resolves to.

## Architecture

```mermaid
flowchart LR
    client((Client))

    subgraph svc["order-service :8080"]
        api["OrderController"]
    end

    db[("Database<br/>H2 (local) / PostgreSQL (docker, prod)")]
    cache[("Cache<br/>Caffeine (local) / Redis (docker, prod)")]
    queue[["Message queue<br/>in-memory (local) / Redis pub-sub (docker, prod)"]]
    pricing["Pricing API<br/>(external backing service)"]
    idp["Identity Provider<br/>demo HS256 (local, docker) / real OIDC (prod)"]

    idp -.->|issues JWT| client
    client -->|"Bearer JWT"| api
    api --> db
    api --> cache
    api --> queue
    api --> pricing
```

Every box other than `order-service` itself is an **attached resource**,
addressed only through config (factor 4). Swapping any of them - H2 for
Postgres, in-memory events for Redis pub-sub, the demo token issuer for a
real OIDC provider - is a profile change, never a code change.

## Where each factor lives

| # | Factor | Code |
|---|---|---|
| 1 | Single Codebase | This repo. One Git history, one service; environments differ by config (see #3), never by branch. |
| 2 | Dependencies | `pom.xml` (every version pinned) + `mvnw`/`.mvn/wrapper` (Maven itself is pinned too). |
| 3 | Configuration | `application.yml` / `application-docker.yml` / `application-prod.yml` - every environment-specific value is `${ENV_VAR:default}`. |
| 4 | Backing Services | `events/OrderEventPublisher.java` (+ `InMemoryOrderEventPublisher`, `RedisOrderEventPublisher`), `service/RestPricingClient.java`, `config/CacheConfig.java`, `spring.datasource.*` in `application*.yml`. |
| 5 | Design, Build, Release, Run | `Dockerfile` (build → one immutable artifact) + `.github/workflows/ci-cd.yml` (`build` / `release` / `run` as three separate jobs). |
| 6 | Processes | `domain/Order.java` + `OrderRepository` - all order state lives in the database; the process itself holds none of it. |
| 7 | Port Binding | `server.port: ${PORT:8080}` in `application.yml`; `OrderController` is reachable purely because Spring Boot's embedded Tomcat binds that port. |
| 8 | Concurrency/Scalability | `k8s/deployment.yaml` (`replicas: 3`) + `k8s/hpa.yaml` - scaling is more identical stateless pods, never more threads. |
| 9 | Disposability | `server.shutdown: graceful` (`application.yml`), `Dockerfile` `HEALTHCHECK`, `k8s/deployment.yaml` `preStop` hook + `terminationGracePeriodSeconds`. |
| 10 | Environment Parity | `docker-compose.yml` + `application-docker.yml` - deliberately shaped to match `k8s/` + `application-prod.yml`, not just "whatever runs on my laptop." |
| 11 | Logs | `logback-spring.xml` - structured JSON to stdout only, no log files, no rotation. |
| 12 | Admin Processes | `admin/AdminTaskRunner.java` (`@Profile("admin")`) + the web-server-off switch in `OrderServiceApplication.main()`. |
| 13 | Telemetry | `management.*` in `application.yml` (Actuator, Micrometer, OTLP tracing), `docker-compose.yml` (otel-collector, Jaeger, Prometheus), `observability/`. |
| 14 | Security | `config/SecurityConfig.java` - OAuth2/JWT resource server, scope-based authorization; `api/DemoAuthController.java` for the local-only token issuer. |
| 15 | API First | `openapi/orders-api.yaml` - the contract, written first; `config/OpenApiConfig.java` serves the live, always-in-sync version of it. |

Patterns intentionally out of scope for this demo: a real IdP in
docker-compose (wiring Keycloak/Auth0/Cognito is left as the one seam you
complete for your own environment - see `SecurityConfig`), and a service
mesh / mTLS layer. The article covers what those buy you and what they
cost; this repo focuses on making the other 15 factors concrete.

## Prerequisites

- Java 17+
- Maven (or the included `./mvnw` wrapper)
- Docker + Docker Compose (optional, for the full-parity run)

## Run it

```bash
git clone https://github.com/samirsahoo/fifteen-factor-order-service.git
cd fifteen-factor-order-service
```

**Option A — zero infrastructure, one command:**

```bash
./mvnw spring-boot:run
```

Runs with H2, an in-memory event bus, a Caffeine cache, and a local demo
JWT issuer - nothing else to stand up.

**Option B — docker-compose, production-shaped infrastructure:**

```bash
docker compose up --build
```

Brings up `order-service` alongside PostgreSQL, Redis (cache *and* message
queue), an OpenTelemetry Collector, Jaeger, and Prometheus - the same
config keys as prod, pointed at real backing services instead of embedded
ones (factor 10, Environment Parity).

Either way the service listens on `http://localhost:8080`.

## Walkthrough

**1. Get a demo access token** (local/docker only - this endpoint does not
exist when `prod` is active):

```bash
TOKEN=$(curl -s "http://localhost:8080/auth/token?scope=orders.read+orders.write" | jq -r .accessToken)
```

**2. Create an order:**

```bash
curl -i -X POST http://localhost:8080/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"sku":"WIDGET-1","quantity":3,"currency":"USD"}'
```

The response includes a price from `RestPricingClient` - since no separate
pricing service is running for this demo, it falls back to a deterministic
price and logs a warning explaining why (see the class Javadoc for what a
real production fallback would look like instead).

**3. List and fetch orders:**

```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/orders
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/orders/{orderId}
```

**4. Cancel one:**

```bash
curl -i -X POST http://localhost:8080/orders/{orderId}/cancel \
  -H "Authorization: Bearer $TOKEN"
```

**5. Scope enforcement** — a read-only token can't create orders:

```bash
READ_ONLY=$(curl -s "http://localhost:8080/auth/token?scope=orders.read" | jq -r .accessToken)
curl -i -X POST http://localhost:8080/orders \
  -H "Authorization: Bearer $READ_ONLY" \
  -H "Content-Type: application/json" \
  -d '{"sku":"WIDGET-1","quantity":1,"currency":"USD"}'
# 403 - insufficient_scope
```

**6. Run the admin process** (factor 12 — purges old cancelled orders, as
its own short-lived run, not an HTTP endpoint):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=admin \
    -Dspring-boot.run.arguments="--olderThanDays=30"
```

**7. Look under the hood:**

```bash
curl http://localhost:8080/swagger-ui/index.html        # API-first contract, live
curl http://localhost:8080/actuator/health/liveness     # liveness probe
curl http://localhost:8080/actuator/health/readiness    # readiness probe
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/actuator/prometheus  # metrics
```

With `docker compose up`, traces are visible in Jaeger at
`http://localhost:16686` and scraped metrics in Prometheus at
`http://localhost:9090`.

## Tests

```bash
./mvnw verify
```

`OrderServiceImplTest` covers the order lifecycle in isolation;
`OrderControllerTest` exercises scope-based authorization through the real
Spring Security filter chain (`SecurityConfig`) using MockMvc.

## License

MIT — see [LICENSE](LICENSE).

---

Companion to [*15-Factor Methodology for Cloud Native
Applications*](https://medium.com/@sahoo.samir/15-factor-methodology-for-cloud-native-applications-6660a0f5e72d)
by [Samir Kumar Sahoo](https://www.linkedin.com/in/samirksahoo/), Principal
Architect.
