# Personal Memory Assistant

Record a fact in your own words and find it later, even if you use different words or a different language.
The main use case is finding possessions without keeping a structured inventory.

> **Remember** “Snow chains are under the workbench in the village house.”
>
> **Ask** “Where are my tire chains?”

The first working REST API will save statements even when the embedding server is offline.
They may become searchable later. Each match will include the original statement, when
it was recorded and how closely it matches the query. A generated answer can come later.

## Run locally

The [scaffold](docs/roadmap.md#1-scaffold-the-application) starts one Spring Boot application
with PostgreSQL and Actuator health checks. Memorize, recall and model calls are planned for
later milestones. No AI server or provider key is needed.

Use JDK 25 and a running Docker engine with Compose v2 supporting `up --wait`. Run the
commands below from the repository root. The first build downloads Maven, dependencies and
container images.

### Build and test

```sh
./mvnw clean verify
```

Testcontainers starts its own fresh PostgreSQL database. The tests check model configuration,
Flyway, a pgvector operation and the HTTP health endpoints. They run without Compose or `.env`.

### Start the database and application

On first use, create a private `.env` with a random database password. This example uses
OpenSSL. Keep the file for subsequent runs because PostgreSQL initializes credentials only
when the volume is empty.

```sh
if [ ! -e .env ]; then
  (umask 077
   cp .env.example .env
   printf '\nPOSTGRES_PASSWORD=%s\n' "$(openssl rand -hex 24)" >> .env)
fi
```

Both Compose and the `local` Spring profile read [these settings](.env.example) from `.env`.
Use plain `KEY=value` lines. Set `POSTGRES_PORT` if port 5432 is busy. To change the HTTP port,
set `SERVER_PORT` in the environment.

```sh
docker compose up -d --wait
java -jar application/target/application-0.1.0-SNAPSHOT.jar --spring.profiles.active=local
```

HTTP and PostgreSQL bind to loopback. The API has no authentication. Keep it local.
Flyway enables the `vector` extension on startup. There are no memory tables yet.

### Check health and shut down

In another terminal, expect HTTP 200 and `"status":"UP"` for each check. Readiness includes
database connectivity. Liveness checks the application itself.

```sh
curl -fsS http://127.0.0.1:8082/actuator/health
curl -fsS http://127.0.0.1:8082/actuator/health/liveness
curl -fsS http://127.0.0.1:8082/actuator/health/readiness
```

Stop Java with Ctrl+C, then run `docker compose down`. The named volume retains the database.

## Project layout and versions

The Maven group and Java package root are `io.github.vmetlxor.mindshelf`. The parent
artifact is `mindshelf`.

| Module | Responsibility |
| --- | --- |
| [application](application) | Only executable JAR. Wires both libraries, MVC, validation, profiles and Actuator. |
| [memory](memory) | Spring JDBC, PostgreSQL and Flyway migrations. Depends on `ai` through `ai.api` only. |
| [ai](ai) | [Embedding contract](docs/architecture.md#required-embedding-boundary) and model configuration. Independent of `memory`. |

The wrapper uses Maven 3.9.16. The parent inherits Spring Boot 3.5.16 dependency and plugin
management, including JUnit Jupiter 5.12.2, Testcontainers 1.21.4, Flyway 11.7.2 and PostgreSQL
JDBC 42.7.11. The Spring AI 1.1.8 BOM reserves compatible versions for the future adapter.
Compose and Testcontainers use [the same PostgreSQL 17 image](docs/decisions/006-postgresql-environments.md)
with pgvector 1.0.0 on Bookworm for time zone alias support.

**Support status.** The project requires JUnit 5. Spring Boot 3.5.16 supports
[Java 25](https://docs.spring.io/spring-boot/3.5/system-requirements.html) and is the
[last open-source release of Boot 3.5](https://spring.io/blog/2026/06/25/spring-boot-3-5-16-available-now/).
Review the JUnit requirement before moving to a maintained Boot 4 line with JUnit 6.

## Project guide

- The [requirements map](docs/requirements.md) connects each requirement to its milestone and acceptance checks.
- [Product](docs/product.md) covers use cases, intended API responses and scope.
- The [domain model](docs/product.md#conceptual-domain-model) and [glossary](GLOSSARY.md)
  explain how memories support suggestions about possessions.
- [Architecture](docs/architecture.md) defines the stack and module boundaries.
  The [decision records](docs/architecture.md#decision-records) distinguish settled choices from
  open questions about embedding storage and recovery after outages.
- [Roadmap](docs/roadmap.md) lists implementation steps, completion checks and questions to resolve before each step.
- [AGENTS.md](AGENTS.md) gives repository-wide development and approval rules.
