# Working on Personal Memory Assistant

## Project context

Before development, read the [requirements map](docs/requirements.md), [product requirements](docs/product.md),
[architecture](docs/architecture.md) and relevant [milestone](docs/roadmap.md). Inspect existing work
and read any documentation for the affected modules before editing.

Consult the [decision records](docs/decisions/) before making architectural decisions.
Flag architectural implications early. Treat proposals as pending review. In particular,
[embedding storage](docs/decisions/003-embedding-storage.md) and
[write availability](docs/decisions/004-write-availability.md) are still open.
Implement only the requested scope and preserve unrelated changes.

## Module boundaries

- Use the Maven Wrapper and Java 25. The parent artifact is `mindshelf`. The Maven group
  and Java package root are `io.github.vmetlxor.mindshelf`.
- Keep [one Spring Boot executable](docs/decisions/001-module-boundaries.md) in `application`.
  It wires both libraries and owns profiles, application configuration and Actuator.
- Keep memory endpoints, business rules, Spring JDBC (`JdbcClient`) and Flyway migrations in
  `memory`. Put migrations in `memory/src/main/resources/db/migration`. Restrict imports from
  `ai` in the `memory` module to `io.github.vmetlxor.mindshelf.ai.api`.
- Keep the embedding contract, model configuration, Spring AI and provider SDKs in `ai`.
  Never depend on `memory` from `ai`. Keep document and query embedding distinct and
  expose model identity and dimensions without provider-specific types.

## Development rules

- Organize code by capability. Prefer constructor injection, explicit types, meaningful names
  and records for immutable DTOs. Add abstractions, modules or dependencies only for concrete needs.
- Manage stable dependency and plugin versions in the [parent POM](pom.xml) using the Spring Boot
  parent and Spring AI BOM. Get approval for prereleases. Review the [JUnit 5 constraint](README.md#project-layout-and-versions)
  before upgrading Spring Boot across major versions.
- Preserve original memory text and recording time. Treat embeddings as replaceable and identify
  their model. Use [exact cosine distance in PostgreSQL](docs/decisions/002-vector-search.md)
  with pgvector. Compare only compatible embeddings, even when dimensions match.
- Bind the unauthenticated HTTP API and the published PostgreSQL port to loopback. Keep startup and health checks
  [independent of AI servers](docs/decisions/005-startup-and-health.md). Readiness includes PostgreSQL.
  Document local settings in `.env.example`. Never commit credentials or private memory data.

## Verification and handoff

- Run `./mvnw clean verify` before completing substantial changes. Unit test business logic with
  JUnit 5. Test wiring with Spring Boot and persistence with Testcontainers using the
  [same pgvector image as Compose](docs/decisions/006-postgresql-environments.md).
  Database tests must use a fresh database without the developer's Compose service or `.env`.
- Use deterministic embeddings in automated tests. Tests must run without AI servers, provider
  credentials or network calls to AI providers. Never disable or weaken tests to get a green build.
- Update the relevant docs when behavior or architecture changes. Report changes, checks run,
  anything unverified and remaining issues.

## Ask for approval first

- Introducing infrastructure or major dependencies.
- Changing module boundaries or making incompatible API changes.
- Performing destructive database operations.
- Sending private memory content to external AI providers.

## Mandatory code review workflow

After completing any non-trivial implementation task:

1. Run the Maven verification lifecycle:
   ./mvnw verify

2. Execute an independent code review:
   codex review --uncommitted

3. Wait for the review to complete.

4. Evaluate all findings independently.

5. Fix confirmed defects and add regression tests
   where appropriate.

6. Run verification again after modifications.

7. Request a second review if necessary.

8. Report:
  - Review findings
  - Accepted findings
  - Rejected findings and justification
  - Test results
  - Remaining concerns

Limit review cycles to two.

Never silently skip a failed review command.
Never commit or push without explicit approval.
