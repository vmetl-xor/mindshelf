# Mindshelf architecture

Mindshelf runs as one Spring Boot process backed by PostgreSQL. The current
[scaffold](roadmap.md#1-scaffold-the-application) exposes health checks, loads embedding
configuration and enables pgvector. The [memory API](product.md#planned-rest-contract),
inference adapter and search are planned.

**Required** decisions constrain the design even when implementation is scheduled for a
later milestone. **Implemented** describes the current code. **Proposed** decisions await
review. The [roadmap](roadmap.md) lists open questions for each milestone.

## Required module boundaries

The [parent Maven project](../pom.xml) is `io.github.vmetlxor.mindshelf:mindshelf`.
The Java package root is `io.github.vmetlxor.mindshelf`. Arrows show the allowed dependencies
between the three modules of the modular monolith.

```text
application ──▶ memory ──▶ ai (public API only)
     └───────────────────▶ ai
```

| Module | Owns | Boundary |
| --- | --- | --- |
| `application` | Spring Boot entry point, profiles, application configuration, wiring, Actuator and health endpoints | Only executable JAR. Composes both libraries. |
| `memory` | Memory REST endpoints, lifecycle, search orchestration, database tables, migrations and JDBC access | Uses the public AI contract. Its domain stays independent of Spring AI, provider SDKs and pgvector types. |
| `ai` | Provider-independent capabilities, model configuration, provider adapters and inference failure handling | No dependency on `memory` or knowledge of memory rules. Spring AI stays internal. |

The [entry point](../application/src/main/java/io/github/vmetlxor/mindshelf/MindshelfApplication.java)
sits at the package root so component scanning reaches both libraries. Only `application`
applies the Spring Boot packaging plugin. The two libraries produce ordinary JARs.

Group code by capability. The `ai.api` package is public to `memory`. Keep `ai.configuration`
internal. Maven establishes the module dependencies, so check package imports during review.
**Proposed** future packages include `memory.api`, `memory.domain`, `memory.application`,
`memory.persistence` and `ai.internal.embedding`. Introduce them only when they have code.

## Required stack

| Area | Choice |
| --- | --- |
| Runtime and build | Java 25 LTS, Maven Wrapper, Spring Boot |
| HTTP | Spring MVC, Jakarta Bean Validation, Spring Boot Actuator |
| AI | Provider-independent embedding API, with Spring AI reserved for the adapter in `ai` |
| Storage | PostgreSQL with pgvector, Spring JDBC (`JdbcClient`), Flyway |
| Verification and local infrastructure | JUnit 5, Spring Boot tests, Testcontainers, Docker Compose |

The parent inherits Spring Boot dependency and plugin management and imports the Spring AI BOM.
The BOM pins versions without loading a provider. Use stable releases. Prereleases require
approval. The [version guide](../README.md#project-layout-and-versions) records why the build
uses Spring Boot 3.5 with JUnit 5 and the support implications of this choice.

## Required embedding boundary

In [`ai.api`](../ai/src/main/java/io/github/vmetlxor/mindshelf/ai/api), `EmbeddingService`
separates `embedDocument` from `embedQuery` because preprocessing may differ. Its `model()`
method returns an `EmbeddingModel` with a nonblank identifier and positive dimensions.
Spring binds `mindshelf.embedding` and registers the model metadata as a bean. The service is
currently an interface. The [recording milestone](roadmap.md#2-record-a-memory) adds its
implementation. Keep provider requests, responses and exceptions inside `ai`.

| Local development setting | Initial value |
| --- | --- |
| Server | External llama.cpp with an OpenAI-compatible HTTP API |
| Base URL and embedding path | `http://localhost:8081` and `/v1/embeddings` |
| Embedding model | `ggml-org/bge-m3-Q8_0-GGUF` |
| Dimensions | 1024 |
| Connect and read timeouts | 2 seconds and 30 seconds |

The [environment example](../.env.example) lists overrides for these settings and the optional
API key. The application neither downloads nor starts models. HTTP port 8082 leaves port 8081
for embeddings and 8080 available for a future generation server. Recall needs no generation adapter.

## Required storage and retrieval

PostgreSQL is the only database. Use Spring JDBC and apply schema changes through Flyway
in `memory`. Do not generate schema through Hibernate. The [first migration](../memory/src/main/resources/db/migration/V1__enable_pgvector.sql)
enables `vector` only. The configured dimensions are a model setting. The physical table
layout and column dimensions remain [under review](decisions/003-embedding-storage.md).

The [first working API](product.md#required-behavior-for-the-first-working-version) requires
two kinds of data.

- A memory contains a UUID, the exact original text and recording time (`recordedAt`).
- A replaceable embedding contains the memory ID, model identifier, vector and its own creation time.
  Regenerating embeddings must preserve the original text and recording time.

Recording the original must succeed during an AI outage when PostgreSQL is available.
A saved memory can temporarily lack an embedding. The backend must make it searchable
after recovery. The [write availability review](decisions/004-write-availability.md)
still covers recovery and how to communicate this delay.

For [recall](roadmap.md#3-recall-memories), `memory` will request a query embedding from `ai`
and ask PostgreSQL to rank compatible embeddings by exact cosine distance. Equal dimensions
alone cannot establish compatibility. Keep all vector comparisons in PostgreSQL. The score
conversion, result limit and threshold policy remain open.

## Local operation

The [local setup](../README.md#run-locally) uses Docker Compose for PostgreSQL with pgvector,
a persistent volume and a database health check. Compose and the local Spring profile read
the same `.env` file. The HTTP server and published database port default to
`127.0.0.1:8082` and `127.0.0.1:5432` respectively. Keep unauthenticated services local.
Actuator exposes health, liveness and readiness. Readiness includes PostgreSQL. Startup and
health checks run without a model server.

## Verification

Run `./mvnw clean verify` from the repository root. JUnit 5 covers model invariants.
The Spring Boot test uses a random HTTP port and a fresh Testcontainers database to check
configuration binding, Flyway, pgvector and the health endpoints. Tests that need embeddings
use deterministic vectors. Keep live inference and provider credentials out of automated tests.

## Decision records

| Record | Status |
| --- | --- |
| [001 · Deploy three modules as one application](decisions/001-module-boundaries.md) | Required · implemented in milestone 1 |
| [002 · Rank memories in PostgreSQL](decisions/002-vector-search.md) | Required · planned for milestone 3 |
| [003 · Store embeddings separately](decisions/003-embedding-storage.md) | Proposed · review before milestone 2 |
| [004 · Handle embedding failures during writes](decisions/004-write-availability.md) | Recording during AI outages required · implementation under review |
| [005 · Keep startup and health independent of inference](decisions/005-startup-and-health.md) | Required · implemented in milestone 1 |
| [006 · Use the same pgvector image for development and tests](decisions/006-postgresql-environments.md) | Implemented in milestone 1 |
