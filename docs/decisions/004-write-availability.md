# ADR 004 · Handle embedding failures during writes

**Proposed · review before implementing memorize**

The initial flow generates an embedding before persistence. The future asynchronous flow must
save the original even when AI is offline. Startup without an AI server is required in either case.

For the first working version, validate the statement and request its embedding before opening
a database transaction. Save the original and embedding together in one transaction. Report
success only after commit. If inference fails, return a clear error indicating the statement was
not saved. Roll back both inserts if either fails.

Every successful recording is immediately searchable, and no transaction waits on a model call.
The cost is that an AI outage blocks recording. A user would need to keep the text and retry.

If accepting notes offline is essential at launch, save originals first instead. That requires
defining how pending memories are reported, retried and made searchable. Resolve this product
choice before adding a worker or changing the success contract.
