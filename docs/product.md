# Product requirements

## Goal and use cases

Mindshelf is a general-purpose personal memory assistant. People should be able to save
statements in their own words and find them again without remembering the exact wording.
Locating possessions is the first specialized use case. A memory about library hours or
a relative's favorite flowers is equally valid. People can record a memory without
registering items or locations, splitting the statement or answering follow-up questions.

| Someone records | Later they ask | What successful recall looks like |
| --- | --- | --- |
| “Snow chains are under the workbench in the village house.” | “Where are my tire chains?” | Find the statement despite the synonym. |
| The same statement in English | “Де мої ланцюги протиковзання?” | Find it across languages and preserve the English text. |
| “The library closes early on Fridays.” | “When are library hours shorter?” | Find a note unrelated to possessions. |

These are retrieval goals. Actual language coverage and ranking quality depend on the embedding
model and need separate evaluation from deterministic software tests.

## Conceptual domain model

A [memory](../GLOSSARY.md#language) preserves what someone said and when they recorded it.
An **interpretation** describes what Mindshelf understood. An **inference** is a
conclusion supported by one or more memories. Both can change as new evidence arrives.
A **question** asks for information. Asking “Did I leave my passport in the car?” never
creates a memory or counts as evidence that the passport is in the car.

The first version records and retrieves original statements. The following example
shows how later interpretation and inference can build on that foundation.

| What happens | What Mindshelf can conclude |
| --- | --- |
| Monday · “I put my screwdriver in the red toolbox.” | The toolbox is a location for the screwdriver. |
| Tuesday · “I moved the red toolbox into the trunk of my car.” | The same toolbox is now the item being moved. The car is a final location. |
| “Where is my screwdriver?” | “Probably in the red toolbox in your car's trunk.” This inference depends on both memories. |
| “Actually, I took the screwdriver out before moving the toolbox.” | The move still stands. The screwdriver's current location is unknown. |

### Clarifying and forgetting

People can correct Mindshelf's interpretation without changing what they said. After
“I left the keys at Alex's place,” the clarification “By Alex I meant my brother”
changes who Alex refers to. Reconsider any conclusions that depended on the earlier
interpretation. Preserve the original words and recording time.

People can explicitly ask Mindshelf to forget a memory permanently. Remove the original
and its derived search data. Discard interpretations and inferences that have lost their
only support. Independent memories remain available. For example, forgetting Monday's
memory above leaves Tuesday's account of the toolbox move intact.

### Recording and interpreting a memory

Recording can succeed even when Mindshelf understands only part of a memory or none
of it. Acknowledge the saved original without asking the person to approve an
interpretation. Clarification can wait until a question depends on it.

One memory can describe several events. Keep the original intact and use each clear
statement independently, carrying over shared times and places only where the wording
supports it. In “I put the screwdriver in the toolbox. It's in the garage,” the first
sentence establishes containment even if “it” could refer to either object.

Use clear references across recordings in the same active conversation. After “I left
my drill in the garage,” the follow-up “I moved it to the basement” can refer to the
drill. Keep unrelated recordings independent when context is insufficient.

## Finding possessions beyond the first version

The goal is to suggest where to look for an item based on its last known location,
even when an older memory matches the question more closely. People should also be able
to ask what they keep at a given location.

Mindshelf preserves quantities in the original text without tracking stock levels.
If someone records putting twelve batteries in a drawer and later moving four to a
backpack, Mindshelf can suggest where to look without calculating how many remain.

### What makes a location answer complete?

A [final location](../GLOSSARY.md#language) tells someone where to look or whom to ask
for an item. The same rule applies to everyone, regardless of ownership. No address,
coordinates or contact details are required.

- **Real estate properties** include a country house, a rented apartment or an office.
- **Vehicles** include a friend's car and a towed camper.
- **People** can be identified by a first name, a full name, a relationship or a role.
  “Alex has it,” “I lent it to my neighbor” and “My brother took it” each identify
  whom to ask.
- **Organizations** can be identified without a specific branch or employee.
  “I sent my laptop to Apple for repair” is enough to suggest contacting Apple.

The same physical thing can be a stored item and a location. Someone can look for a red
toolbox or ask where to find the screwdriver inside it. Containers such as backpacks
and toolboxes are intermediate locations. Keep useful directions and omit redundant
geography. “In the blue box on the top shelf of the bedroom wardrobe in your city
apartment” is enough if the person knows the apartment. Give more detail on request.

| Known location of the red toolbox | Answer to “Where is my screwdriver?” |
| --- | --- |
| Unknown | “It's in the red toolbox. I don't know where the toolbox is.” |
| Second shelf in the garage at the village house | “It's in the red toolbox on the second shelf in the garage at the village house.” |
| Trunk of my car | “It's in the red toolbox in the trunk of your car.” |

If the final location is unknown, share the available directions. Mention a gap when
it matters for finding the item. “Under the old oak tree near the lake” can be useful
on its own even though the tree is an intermediate location.

### Contents and movement

When someone asks what they keep in the garage, include items inside containers there,
however deeply nested. If they later take the toolbox to the car, infer that its contents
go with it unless there is evidence to the contrary. Make the inference clear in the
answer. If a hammer was on top of the toolbox or a wrench was behind it, their proximity
alone gives no reason to assume they moved with it.

The same reasoning applies when someone takes a container. If a lens was in a backpack
and Alex borrowed the backpack, suggest that Alex probably has the lens inside it.

A later observation can overturn an inference. If someone finds the screwdriver in
the kitchen after moving its toolbox to the garage, suggest the kitchen. Subsequent
moves of the toolbox no longer imply that the screwdriver moved with it.

Treat a vehicle's parking place separately from the things stored in it. Someone can
record where they parked without having to log every trip to keep track of the toolbox
in the trunk. If the car is temporarily parked in the garage, exclude its contents by
default when answering “What do I keep in the garage?”

### Moves, removals and corrections

Use the order of events when it is known. If someone records moving the drill to the
garage on Monday and writes on Wednesday that it was in the basement on Sunday, the
garage remains the last known location. Preserve each memory's original recording time.

“I was mistaken. The drill was in the basement all along” corrects the earlier account.
“I moved the drill to the basement” describes a change of location. If someone records
taking a passport out of the safe without saying where it went, report the removal and
say that its current location is unknown.

“I checked the garage. The drill isn't there” rules out the garage even without a
new location. If no other evidence remains, say the current location is unknown.

### Returns, losses and past locations

“Alex returned my drill” ends the loan. Stop suggesting Alex and say that the drill's
storage location is unknown unless another memory establishes it. A sale, gift, disposal
or loss also rules out presenting the previous storage location as current. Keep the
original memories available to explain what happened.

People can ask where an item was at a particular time, who borrowed it before someone
else or when they last saw it. Answer for the time in question. For a lost passport,
distinguish the last place it was seen from its unknown current location.

### Names and uncertainty

Recognize different names for the same place across languages when the memories support
that conclusion. If “the cottage” and “дача” could be different properties, keep that
ambiguity visible.

Preserve the description the person used. If earlier memories mention “Alex from work”
and “Alex from the village,” accept “Alex has my pressure washer” without choosing
between them or requiring clarification.

If the only known drill is “my cordless drill,” assume “I put my drill in the basement”
refers to it. Revisit that assumption if new evidence appears. If two drills are known
and either could be meant, accept the memory without assigning the move to either one.
The person can clarify later.

For a general request such as “Where can I find a USB-C cable?”, suggest both the office
and the country house if the person keeps cables in both places. A second mention alone
does not imply a move.

Preserve whether the person reports an observation, expresses a belief, gives several
possible locations, describes a habit or states an intention. “I usually keep the drill
in the garage” and “I'll put it there tomorrow” both leave its current location open.
If someone saw their passport in the safe on Monday and thinks it might be in the car
on Friday, present both accounts with their dates and make the uncertainty clear.

When equally credible accounts conflict and their event order is unknown, show both
and explain the conflict. Neither recording order nor similarity settles what happened.

### Explaining suggestions

Base every personal suggestion on recorded memories or inferences they support.
If there is no relevant evidence, say so. Omit generic guesses by default.

Age alone never invalidates a memory. If the only record places the medals in the attic
ten years ago, suggest the attic and say when the person recorded that observation.

People can ask why Mindshelf suggested a location. Show the original memories and their
recording times, including each step behind an inference. For example, a suggestion to
look in the car for a screwdriver might rely on one memory placing it in the red toolbox
and a later one describing the move of the toolbox into the trunk.

## Required behavior for the first working version

**Memorize** saves the exact statement, a unique ID and the recording time as soon as
the backend accepts a valid statement. Acknowledge the memory once the original is
durably saved. Recording must work while the embedding server is unavailable.

Preserve as much of an intentional recording as possible when something goes wrong.
Distinguish saving the entire text with work still pending from receiving only a fragment
of the text. The [handling of interrupted submissions](decisions/004-write-availability.md#open-for-review)
remains open.

**Search availability** can follow recording. Generate the document embedding with its
model identifier when possible. If that step fails, keep the original and make it
searchable after recovery without requiring the person to submit it again. Preserve
the original ID, text and recording time throughout. A successful save alone does
not guarantee immediate semantic search.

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

Response confirming that the original was saved. How to report pending search
availability remains [open for review](decisions/004-write-availability.md).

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
Conversation, interpretation, location suggestions and explicit forgetting are later
capabilities. Offline capture on a mobile device is a [future use case](roadmap.md#later-possibilities)
outside the current backend scope.
