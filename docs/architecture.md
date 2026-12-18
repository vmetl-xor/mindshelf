# Proposed architecture

This is the target design for the [product](product.md). **Required** means the specification
explicitly chose it. **Proposed** identifies a recommendation awaiting review. **Open** questions
are listed at the [milestone](roadmap.md) where the answer matters.

## Required module boundaries

Build one modular monolith with a parent Maven POM and three modules. Arrows indicate allowed
dependencies between modules.

```text
application ──▶ memory ──▶ ai (public API only)
     └───────────────────▶ ai
```

| Module | Owns | Boundary |
| --- | --- | --- |
| `application` | Spring Boot entry point, profiles, application configuration, wiring, Actuator and health endpoints | Only executable JAR. Composes both libraries. |
| `memory` | Memory REST endpoints, lifecycle, search orchestration, database tables, migrations and JDBC access | Uses the public AI contract. Its domain stays independent of Spring AI, provider SDKs and pgvector types. |
| `ai` | Provider-independent capabilities, model configuration, provider adapters and inference failure handling | No dependency on `memory` or knowledge of memory rules. Spring AI stays internal. |

Group code by capability. **Proposed** package names within `memory` are `api`, `domain`,
`application` and `persistence`. Within `ai`, use `api`, `configuration` and `internal.embedding`.
Introduce packages only when they have code. The Maven dependency on `ai` alone cannot enforce
package visibility, so review imports at that boundary.

## Required stack

| Area | Choice |
| --- | --- |
| Runtime and build | Java 25 LTS, Maven Wrapper, Spring Boot |
| HTTP | Spring MVC, Jakarta Bean Validation, Spring Boot Actuator |
| AI | Spring AI behind a small capability API |
| Storage | PostgreSQL with pgvector, Spring JDBC (`JdbcClient`), Flyway |
| Verification and local infrastructure | JUnit 5, Spring Boot tests, Testcontainers, Docker Compose |

Select mutually compatible stable releases during scaffolding. Manage dependency and plugin
versions in the parent POM, using the Spring AI BOM where appropriate. Prereleases require approval.

## Required embedding boundary

The public API distinguishes embedding a document from embedding a query so that models can
preprocess them differently. It exposes the model identifier and vector dimensions. Provider
request types, responses and exceptions stay behind the adapter. The application can start
without a running model server.

| Local development setting | Initial value |
| --- | --- |
| Server | External llama.cpp with an OpenAI-compatible HTTP API |
| Base URL and embedding path | `http://localhost:8081` and `/v1/embeddings` |
| Embedding model | `ggml-org/bge-m3-Q8_0-GGUF` |
| Dimensions | 1024 |

Externalize endpoints, credentials, model names, dimensions and timeouts. The application neither
downloads nor starts models. A future generation server may use port 8080. Avoid a port collision
if both services run locally. The first version of recall needs no generation adapter.

## Required storage and retrieval

PostgreSQL is the only database. Apply schema changes through Flyway, starting with enabling
the `vector` extension. Do not generate schema through Hibernate. The conceptual records are
independent of the physical table layout.

- A memory contains a UUID, original text and creation time (`recordedAt`).
- An embedding contains the memory ID, model identifier, vector and its own creation time.

During recall, `memory` obtains a query embedding from `ai` and asks PostgreSQL to rank compatible
embeddings by exact cosine distance. Return the original texts and timestamps with the results.
Keep all vector comparisons in PostgreSQL. See the proposals below for storage and write failures.

## Local operation

Use Docker Compose for PostgreSQL with pgvector, a persistent volume and a database health check.
Provide a local Spring profile and a documented `.env.example` with safe development values.
Keep the unauthenticated API and database off the public internet. **Proposed** local defaults
bind the HTTP server and published database port to loopback. External configuration should allow
later cloud deployment without adding distributed infrastructure now.

## Decision records

| Record | Status |
| --- | --- |
| [001 · Deploy three modules as one application](decisions/001-module-boundaries.md) | Required |
| [002 · Rank memories in PostgreSQL](decisions/002-vector-search.md) | Required |
| [003 · Store embeddings separately](decisions/003-embedding-storage.md) | Proposed |
| [004 · Handle embedding failures during writes](decisions/004-write-availability.md) | Proposed |
