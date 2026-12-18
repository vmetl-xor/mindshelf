# Personal Memory Assistant

Record a fact in your own words and find it later, even if you use different words or a different language.
The main use case is finding possessions without keeping a structured inventory.

> **Remember** “Snow chains are under the workbench in the village house.”
>
> **Ask** “Where are my tire chains?”

The first working REST API will return the original statement, when it was recorded and how closely it
matches the query. A generated answer can come later.

## Project status

The repository is named `mindshelf`. The project's working name is `memory-assistant`.
There is no runnable application yet. The [first implementation milestone](docs/roadmap.md#1-scaffold-the-application)
will add the Maven build, local database, startup instructions and smoke tests.

## Project guide

- [Product](docs/product.md) covers use cases, intended API responses and scope.
- [Architecture](docs/architecture.md) defines the stack and module boundaries.
  Its [decision records](docs/architecture.md#decision-records) distinguish requirements from proposals.
- [Roadmap](docs/roadmap.md) lists implementation steps, completion checks and questions to resolve before each step.
- [AGENTS.md](AGENTS.md) gives repository-wide development and approval rules.
