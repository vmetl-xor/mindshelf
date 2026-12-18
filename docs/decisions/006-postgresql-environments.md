# ADR 006 · Use the same pgvector image for development and tests

**Implemented in milestone 1**

The database must support PostgreSQL extensions and vector operations. Use the same
`pgvector/pgvector` image tag in [Compose](../../compose.yaml) and the
[Spring Boot integration test](../../application/src/test/java/io/github/vmetlxor/mindshelf/MindshelfApplicationTest.java).
Both run the [Flyway migrations](../../memory/src/main/resources/db/migration) owned by `memory`.

Compose retains local data in a named volume and publishes PostgreSQL on loopback.
Testcontainers starts a fresh database and supplies connection details through
`@ServiceConnection`. The build requires Docker and runs independently of local data,
Compose and `.env`.

The initial image uses PostgreSQL 17 and pgvector 1.0.0 on Debian Bookworm. During
verification the default image rejected the JVM's `Europe/Kiev` time zone alias before
Flyway could connect. Bookworm accepted it. When changing the image, update both references
and check [fresh initialization and local startup](../../README.md#run-locally).
