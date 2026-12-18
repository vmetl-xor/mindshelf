# ADR 001 · Deploy three modules as one application

**Required by the specification**

The first product has a single REST interface and two closely related workflows. AI providers
may change independently of the rules for storing and retrieving memories.

Keep the [three Maven modules](../architecture.md#required-module-boundaries) in one Spring Boot
process. The `ai` module owns a narrow public embedding contract. The `memory` module calls it
and owns the business decisions that follow. For example, `ai` reports an inference failure,
while `memory` decides whether a recording can succeed.

This lets tests replace provider calls with deterministic embeddings. The trade-off is an explicit
dependency from `memory` to the AI contract. Avoid a second abstraction for the same capability,
a generic shared module, separate services or a broker.
