# Product requirements

## Goal and use cases

People should be able to save arbitrary natural-language statements and find them again without
remembering the exact wording. Locating possessions is the first use case. A statement need not
identify an object, a category or even a place.

| Someone records | Later they ask | What successful recall looks like |
| --- | --- | --- |
| “Snow chains are under the workbench in the village house.” | “Where are my tire chains?” | Find the statement despite the synonym. |
| The same statement in English | “Де мої ланцюги протиковзання?” | Find it across languages and preserve the English text. |
| “The library closes early on Fridays.” | “When are library hours shorter?” | Find a note unrelated to possessions. |

These are retrieval goals. Actual language coverage and ranking quality depend on the embedding
model and need separate evaluation from deterministic software tests.

## Required behavior for the first working version

**Memorize** accepts a statement, generates a document embedding and saves the original text,
a unique ID, the recording time and the embedding with its model identifier. Preserve the user's
words exactly. Derived data can be rebuilt and must never replace the original.

**Recall** embeds a natural-language query and returns relevant records in order of semantic
similarity. Each match includes the memory ID, original text, recording time and similarity score.
The score describes how closely the text matches the query. It says nothing about factual accuracy
or whether the recorded location is still current.

If two statements disagree, the initial scope does not include deciding which one is true.
The example answer “Your snow chains were last recorded under the workbench…” illustrates a
future capability. Claiming “last recorded” would also require resolving which records refer to
the same possession and considering their chronology.

## Planned REST contract

The running [scaffold](roadmap.md#1-scaffold-the-application) exposes health checks only.
The examples below describe [memorize](roadmap.md#2-record-a-memory) and
[recall](roadmap.md#3-recall-memories) as planned. IDs, times and scores are illustrative.

### Memorize · `POST /api/v1/memories`

Request

```json
{"text": "Snow chains are under the workbench in the village house."}
```

Response

```json
{
  "id": "5ecae8bc-79f8-4738-a159-a331d7f2e127",
  "recordedAt": "2026-12-15T12:00:00Z"
}
```

### Recall · `POST /api/v1/recall`

Request

```json
{"query": "Where are my tire chains?"}
```

Response

```json
{
  "matches": [
    {
      "memoryId": "5ecae8bc-79f8-4738-a159-a331d7f2e127",
      "text": "Snow chains are under the workbench in the village house.",
      "recordedAt": "2026-12-15T12:00:00Z",
      "similarity": 0.89
    }
  ]
}
```

Both operations require request validation, appropriate HTTP statuses and consistent Spring
`ProblemDetail` errors. Input limits, failure behavior and the rule for returning no matches
remain [open for review](roadmap.md).

## Scope limits

The initial interface is a local REST API without authentication. Leave structured inventories,
property hierarchies, categories and automatic object identification out of the first version.
The [roadmap](roadmap.md#later-possibilities) groups possible extensions.
