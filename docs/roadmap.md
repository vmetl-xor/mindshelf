# Implementation roadmap

Milestone 1 is complete. Milestones 2 and 3 are the proposed sequence
for delivering the [first working API](product.md#planned-rest-contract).

## 1. Scaffold the application

**Implemented and verified.** The [three Maven modules](architecture.md#required-module-boundaries)
produce one executable Spring Boot application. It binds [embedding configuration](architecture.md#required-embedding-boundary),
runs the pgvector migration and exposes Actuator health checks. The [README](../README.md#run-locally)
provides build and startup commands.

- `./mvnw clean verify` passed. The Spring Boot test started PostgreSQL with Testcontainers,
  verified the `vector` extension on a fresh database and exercised all three health endpoints.
- The packaged JAR started against Compose without an AI server. Health, liveness and readiness
  returned HTTP 200 with status `UP`. Restarting Compose and the JAR preserved the migration history.

Before a major Spring Boot upgrade, revisit the [JUnit 5 compatibility and support constraint](../README.md#project-layout-and-versions).

## 2. Record a memory

**Resolve first** — Review [embedding storage](decisions/003-embedding-storage.md) and
[write availability](decisions/004-write-availability.md). Decide whether dimensions must change
without a migration, how to identify model revisions and how to recover unfinished embeddings.
Agree on input limits, success status, pending search availability and failure responses.

Add the memory schema, JDBC persistence, the Spring AI embedding adapter and the memorize endpoint.
Validate input without rewriting the stored statement. Save the original as early as
possible, independently of AI availability.

**Done when** tests record a statement during a simulated AI outage and verify the exact
text, ID and recording time. After recovery, verify the document embedding and model
identity without resubmitting or altering the original. Cover invalid input, incompatible
vectors and database failure. Never confirm a save that failed.

## 3. Recall memories

**Resolve first** — Decide the maximum result count, whether to exclude weak matches and what
to return when nothing qualifies. **Proposed** behavior maps cosine distance to
`similarity = 1 - distance` and returns an empty `matches` array for no results. Scores can be
negative. A minimum similarity threshold needs retrieval examples to justify it.

Add query embedding, [exact pgvector search](decisions/002-vector-search.md) and the recall endpoint.

**Done when** a Testcontainers test with deterministic vectors verifies pgvector ranking and
score conversion. Check that recall uses query embedding, excludes incompatible models and
returns original text and timestamps. Verify that a memory saved during an outage becomes
retrievable after recovery. Distinguish no results from validation and inference errors.
Separately evaluate synonym and cross-language examples with synthetic notes on the local model.
Keep live inference out of the automated build.

## Later possibilities

Defer these until a use case warrants them. Do not reserve modules or install dependencies for them.

- Improve retrieval with model evaluation, inference observability, hybrid lexical search or model migrations.
- Explore [interpretation, clarification and forgetting](product.md#conceptual-domain-model)
  while keeping general-purpose recording available.
- Use the [location requirements](product.md#finding-possessions-beyond-the-first-version)
  to evaluate suggestions against moves, corrections, conflicting accounts and incomplete evidence.
- A future mobile client could capture statements without internet access and send them
  for backend processing when connectivity returns. Mobile work is outside milestones 1–3.
- Consider generative answers grounded in retrieved records, cloud providers, accounts and data isolation,
  and voice input. Revisit privacy and access controls before any public deployment.
