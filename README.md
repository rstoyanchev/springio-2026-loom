# Concurrency and Streaming in the Age of Loom — Spring IO 2026

Demo project comparing concurrency patterns across **WebFlux**, **WebMVC + Virtual Threads**, and **WebMVC + Structured Concurrency**.

## Modules

| Module | Stack | Port |
|---|---|---|
| `backend-server` | Simulated upstream (fast/slow/rate-limited endpoints) | 7070 |
| `webflux-app` | WebFlux + Reactor | 8080 |
| `webmvc-app-classic` | WebMVC + Virtual Threads | 8080 |
| `webmvc-app-structured` | WebMVC + Structured Concurrency (Preview) | 8080 |

## Prerequisites

Java 25 with preview features enabled. The Maven wrapper is included.

## Running

**1. Start the backend (always first, keep running):**
```bash
./mvnw spring-boot:run -pl backend-server
```

**2. Start one of the app modules** (pick one at a time — they all bind to 8080):
```bash
./mvnw spring-boot:run -pl webflux-app
```

```bash
./mvnw spring-boot:run -pl webmvc-app-classic
```

```bash
./mvnw spring-boot:run -pl webmvc-app-structured -Dspring-boot.run.jvmArguments=--enable-preview
```

## Scenarios

All curl commands target `localhost:8080`.

### Fan-out
Two parallel calls to `/hello` and `/world`, results combined.
```bash
curl localhost:8080/hello
```

### Fan-out with per-call timeout (1 s)
`/fast` returns immediately, `/slow` takes 2 s — the slow call times out individually.
```bash
curl localhost:8080/timeout
```

### Fan-out with global timeout (1 s)
Same calls, but the timeout covers the entire operation.
```bash
curl localhost:8080/global-timeout
```

### Limited concurrency (max 2)
Fetches 10 pages from a rate-limited endpoint (max 2 concurrent) without getting 429s.
```bash
curl localhost:8080/concurrency
```
