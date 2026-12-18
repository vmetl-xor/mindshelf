# Working on Personal Memory Assistant

Read [product requirements](docs/product.md), [architecture and decisions](docs/architecture.md)
and the relevant [milestone](docs/roadmap.md). Inspect existing work before editing.
Flag architectural implications early. Treat proposed decisions as pending review.
Implement only the requested scope and preserve unrelated changes.

## Development rules

- Keep one Java 25 Spring Boot executable in `application`. It wires `memory` and `ai`.
  In `memory`, use only the public API of `ai`. Keep Spring AI and provider SDKs inside
  `ai`, which must never depend on `memory`.
- Organize code by capability. Prefer constructor injection, explicit types, meaningful names
  and records for immutable DTOs. Add abstractions, modules or dependencies only for concrete needs.
- Manage stable dependency and plugin versions in the parent Maven POM. Get approval for prereleases.
- Preserve original memory text. Treat embeddings as replaceable and identify their model.
  Use Spring JDBC and Flyway in `memory`. Run similarity searches in PostgreSQL with pgvector.
- Keep unauthenticated services local. Never commit credentials or private memory data.

## Verification and handoff

- Once the wrapper exists, run `./mvnw clean verify` before completing substantial changes.
  Unit test business logic with JUnit. Test wiring with Spring Boot and persistence with
  Testcontainers running PostgreSQL with pgvector.
- Use deterministic embeddings in automated tests. Tests must run without AI servers, provider
  credentials or network calls to AI providers. Never disable or weaken tests to get a green build.
- Update the relevant docs when behavior or architecture changes. Report changes, checks run,
  anything unverified and remaining issues.

## Ask for approval first

- Introducing infrastructure or major dependencies.
- Changing module boundaries or making incompatible API changes.
- Performing destructive database operations.
- Sending private memory content to external AI providers.
