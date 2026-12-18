# ADR 003 · Store embeddings separately

**Proposed · review before the first memory schema migration**

Original text must survive model replacement. A vector column on the memory row would simplify
initial writes, but would couple each original to a single derived representation.

Use a memory table and a related embedding table with the [specified fields](../architecture.md#required-storage-and-retrieval).
Keep one embedding per memory and model identifier. Use an identifier that distinguishes incompatible
revisions and preprocessing settings, even when the server uses the same display name.
Filter searches by that identifier. Regeneration must preserve the original recording time.

Start with one active model and a fixed `vector(1024)` column. Validate dimensions against the schema
and provider output before accepting vectors. A configuration change alone cannot resize this column.
Changing dimensions would require a Flyway migration and regeneration from the original texts.

The extra table costs a join and a second insert. If switching dimensions without a migration
is required from day one, reconsider fixed dimensions before accepting this proposal. Defer
simultaneous search across multiple models.
