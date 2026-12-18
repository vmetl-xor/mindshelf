# ADR 002 · Rank memories in PostgreSQL

**Required by the specification**

Store original statements and vectors in PostgreSQL. Use pgvector to compute exact cosine
distance and order nearest matches first. Compare only vectors from compatible embedding
spaces. Matching dimensions alone do not make two models comparable.

This gives a baseline for measuring ranking and latency without a separate vector store or
copying vectors into Java. Exact search can become expensive as the collection grows. Consider
HNSW or IVFFlat only after measuring a real performance problem and checking the impact on recall.

**Open API detail** — The metric is fixed, but the response field is named `similarity`.
The [recall milestone](../roadmap.md#3-recall-memories) proposes how to map distance to that field.
