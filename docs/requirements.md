# Project requirements

The [product requirements](product.md) define what people can record and recall.
The [architecture](architecture.md) defines the technical constraints. This map connects
each requirement to its acceptance checks in the [roadmap](roadmap.md).

| Requirement | How to verify it | Milestone |
| --- | --- | --- |
| Run one local Java 25 application with PostgreSQL and no AI server. | Start the packaged JAR against Compose. Check health, liveness and readiness on loopback. | [1 · Scaffold](roadmap.md#1-scaffold-the-application) |
| Reproduce the database setup without developer data or credentials. | Run `./mvnw clean verify`. Flyway must enable `vector` in a fresh Testcontainers database. | [1 · Scaffold](roadmap.md#1-scaffold-the-application) |
| Save the original statement and recording time even during an AI outage. | Simulate embedding failure. Verify the saved text, UUID and timestamp, then check that recovery adds a compatible document embedding without resubmission. | [2 · Memorize](roadmap.md#2-record-a-memory) |
| Retrieve original statements by meaning across compatible embeddings. | Use a query embedding and deterministic vectors to check exact cosine ordering in PostgreSQL. Verify returned IDs, text, times and scores. | [3 · Recall](roadmap.md#3-recall-memories) |

Only milestone 1 is implemented. The [REST examples](product.md#planned-rest-contract) describe
planned behavior. Evaluate [synonyms and cross-language retrieval](product.md#goal-and-use-cases)
separately with synthetic notes and a local model. Automated tests must never call an AI provider.

The [decision records](architecture.md#decision-records) identify choices that still need
review. Before milestone 2, decide how to store embeddings, communicate pending search
availability and recover unfinished work. The [conceptual domain model](product.md#conceptual-domain-model)
also describes later capabilities beyond these milestones.
