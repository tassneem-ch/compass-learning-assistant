# Compass - Demo Script

A cold-run script for the defense. Start with a fresh console (`.\scripts\run.ps1`).
No data persists between runs, so every scenario starts from the same seeded world.

---

## Scenario 1 - weak concept -> practice -> progress

**Show:** a quiz changes the map, unlocks a concept, and changes the recommendation.

1. Choose `1` (Knowledge map). Point out:
   - `SQL Joins` is `WEAK` and `review due`,
   - `Subqueries` is `LOCKED (needs SQL Joins >= 60%)`.
2. Choose `5` (Next best step). The first suggestion is
   `Close prerequisite gap "SQL Joins"`, with the reasons and the projection
   `48% -> 79% (+31), unlocks Subqueries`.
3. Choose `3` (Take a quiz) -> `1` (SQL Joins check-up).
   Answer `2`, `true`, `1`, confidence `high` (all correct).
4. Point out the result line: `Mastery changes: SQL Joins 48% -> 94%`
   and `Unlocked: Subqueries`.
5. Choose `5` again. `Subqueries` is now the top suggestion because it is part
   of the goal and no longer locked. The receipt changed because the model
   changed.

---

## Scenario 2 - decay -> review

**Show:** the model remembers that old knowledge fades.

1. Choose `1` (Knowledge map). `SQL Joins` and `Indexing` show
   `review due (was 63%)` and `review due (was 34%)`.
2. Choose `5` (Next best step). `ReviewDueStrategy` explains the relative
   decay and the days since practice, and the decayed concepts compete with
   untouched ones in the merged ranking.

---

## Scenario 3 - AI unavailable

**Show:** the app keeps working when the provider does not.

1. Choose `7` (Toggle AI outage). The menu now shows `[offline]`.
2. Choose `6` (Ask the AI coach) -> `2` (Generate practice questions) -> `2`
   (Joins, explained with Venn diagrams).
3. Point out `[AI OFFLINE - using offline coach]` and that a normal 3-question
   set still appears. Answer it; the result grades and mastery updates as usual.
4. Choose `7` again to bring the provider back, then `6` -> `2` -> `2` to show
   the simulated provider answering again with `[AI ONLINE - simulated provider]`.

---

## Talking points

- Every number on screen comes from one model: the prerequisite graph with
  decaying mastery. The receipts are the model's own fields, not a black box.
- The recommendation is merged from three strategies and de-duplicated by
  reason kind, so the explanation reads as one argument.
- The what-if projection calls the same formula as the real update, so it
  cannot lie.
- AI is an interface with four implementations, two of them decorators; the
  outage is a switch, not a code change.
