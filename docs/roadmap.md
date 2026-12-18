# Implementation roadmap

The current task establishes project context only. Section 12 of the initial specification describes
the **next** task. Its build, startup and test requirements apply to milestone 1. Milestones 2 and 3
are the proposed sequence for delivering the [first working API](product.md#planned-rest-contract).

## 1. Scaffold the application

**Resolve first** — Choose Maven coordinates and a Java package root. The working name
`memory-assistant` does not determine these. Check stable release compatibility across Java 25,
Spring Boot, Spring AI and JUnit 5 before pinning versions. Flag any conflict with the required stack.

- Add the Maven Wrapper, parent POM and [three modules](architecture.md#required-module-boundaries).
  Centralize versions and package only `application` as an executable JAR.
- Wire Spring Boot, configuration, health endpoints and the [embedding contract](architecture.md#required-embedding-boundary).
  Leave model calls and memory endpoints for later. Avoid placeholder responses.
- Add `compose.yaml`, a local profile, `.env.example`, appropriate ignore rules and a Flyway
  migration enabling pgvector. Keep the first migration independent of the memory schema.
- Document prerequisites, selected versions, build, startup, health check and shutdown commands
  in the README. Report the resulting structure, decisions and any limitations.

**Done when** `./mvnw clean verify` passes, a Testcontainers test verifies the extension on a
fresh database, and a Spring Boot test verifies wiring. Also start the packaged application
against local Compose PostgreSQL with no AI server running and check its health endpoint.

## 2. Record a memory

**Resolve first** — Review [embedding storage](decisions/003-embedding-storage.md) and
[write availability](decisions/004-write-availability.md). Decide whether dimensions must change
without a migration, how to identify model revisions and whether recording must survive AI outages.
Agree on input limits, success status and failure responses before exposing the API.

Add the memory schema, JDBC persistence, the Spring AI embedding adapter and the memorize endpoint.
Validate input without rewriting the stored statement.

**Done when** tests verify an exact text round trip, recording time, model identity and document
embedding. Cover invalid input, incompatible vectors, inference failure and database failure
against the agreed persistence and error contracts.

## 3. Recall memories

**Resolve first** — Decide the maximum result count, whether to exclude weak matches and what
to return when nothing qualifies. **Proposed** behavior maps cosine distance to
`similarity = 1 - distance` and returns an empty `matches` array for no results. Scores can be
negative. A minimum similarity threshold needs retrieval examples to justify it.

Add query embedding, [exact pgvector search](decisions/002-vector-search.md) and the recall endpoint.

**Done when** a Testcontainers test with deterministic vectors verifies pgvector ranking and
score conversion. Check that recall uses query embedding, excludes incompatible models and
returns original text and timestamps. Distinguish no results from validation and inference errors.
Separately evaluate synonym and cross-language examples with synthetic notes on the local model.
Keep live inference out of the automated build.

## Later possibilities

Defer these until a use case warrants them. Do not reserve modules or install dependencies for them.

- Improve retrieval with model evaluation, inference observability, hybrid lexical search or model migrations.
- Support asynchronous embedding and structured extraction while saving originals independently of AI availability.
- Explore corrections, location history and conflicting records before making claims about current locations.
- Consider generative answers grounded in retrieved records, cloud providers, accounts and data isolation,
  mobile clients and voice input. Revisit privacy and access controls before any public deployment.
