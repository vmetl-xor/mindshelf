# ADR 005 · Keep startup and health independent of inference

**Required · implemented in milestone 1**

The model server runs outside the application. Developers need to start the application,
apply migrations and check the database even when the model is offline.

Bind the embedding configuration at startup and expose the model identifier and dimensions
through the [public AI contract](../architecture.md#required-embedding-boundary). Keep model
downloads, server startup and inference calls out of application startup and health checks.

The [Actuator configuration](../../application/src/main/resources/application.yaml) exposes
health on the application port. Liveness reflects the application state. Readiness also
requires a working database connection. Flyway runs on startup and requires PostgreSQL.

A healthy application can still encounter an inference failure. The `ai` module handles
provider details. The planned recording API in `memory` must
[preserve recordings during AI outages](004-write-availability.md) even when semantic
search is unavailable.
