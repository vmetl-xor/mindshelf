# ADR 004 · Handle embedding failures during writes

**Recording requirement confirmed · implementation under review before milestone 2**

## Product requirement

The [first working backend](../product.md#required-behavior-for-the-first-working-version)
must save the original statement, ID and recording time as early as possible, even when
the embedding server is unavailable. Confirm a save only once the original is durable.
An embedding failure must leave that memory intact. Make it searchable after recovery
without a second submission or a change to its recording time.

## Trade-off

The earlier proposal required a successful embedding before saving anything. It made
every saved memory immediately searchable, but an AI outage could cost someone a
one-time opportunity to record a thought. Preserving the original takes priority.
Semantic recall may temporarily miss a recently saved memory.

## Open for review

- How should the backend report a saved memory that is still awaiting search availability?
- How should it resume unfinished work after failures and restarts, and handle repeated submissions?
- What can be preserved if the request itself is incomplete or storage cannot confirm a save?

The [embedding storage proposal](003-embedding-storage.md) remains open. Offline mobile
capture is a [separate future use case](../roadmap.md#later-possibilities).
