# Compass - Frozen Scope

**Course:** Object-Oriented Programming - Project 1, AI-Powered Personal Learning Assistant
**Deadline:** 2026-12-01
**Status:** Phase 5 complete (simulated AI, offline fallback, outage demo; 89 tests green)

---

## 1. Pitch

> Compass does not just say "you scored 60%". It shows what you actually know,
> what is decaying, what you are ready to unlock, and the one best thing to do
> next - with the reasoning printed.

The original idea is **not a feature list**. It is a single model executed
deeply:

**A prerequisite graph of concepts, each with a mastery score that grows with
practice and decays with time. Every other feature is derived from that model.**

| Feature | Derived from the model |
|---------|------------------------|
| Progress | average mastery over a course or goal |
| Recommendation | lowest *effective* mastery, weighted by what it unlocks |
| Unlock mechanic | all prerequisites above the threshold |
| Spaced review | decay since `lastPracticed` |
| What-if projection | simulate one practice on a concept |
| Explainability | the reasons are the model's own fields |

This keeps the codebase small while making the demo feel designed rather than
assembled.

---

## 2. Scope tiers

### Tier 1 - required by the brief (must ship)

- `Student`, `Course`, `LearningResource`, `LearningGoal`, `StudySession`,
  `Quiz`, `Question`
- abstract `Question` with `MultipleChoiceQuestion` and `TrueFalseQuestion`
- `AIService` interface with `SimulatedAIService` (API impl optional, not built)
- `RecommendationStrategy` interface with at least two implementations
- sample data, three demo scenarios, tests

### Tier 2 - signature (the reason this project is memorable)

1. Knowledge map with mastery bars, rendered in the console.
2. "Next best step" receipt: every recommendation prints its reasons.
3. Mastery decay and a "review due" signal.
4. What-if projection ("25 min on this concept -> +23%, unlocks X").
5. Confidence-aware quizzing: a correct-but-unsure answer is *fragile knowledge*.

### Tier 3 - stretch only, never at the cost of tests or UML

- `ShortAnswerQuestion` with keyword-overlap grading
- "Teach-back" checkpoint
- 7-day ASCII study heatmap
- JSON save/load

### Explicit non-goals

No GUI, no real AI API calls, no database, no authentication, no NLP
embeddings, no XP/level economy. These add risk without adding rubric points.

---

## 3. Domain model

| Class | Responsibility | OOP concept demonstrated |
|-------|----------------|--------------------------|
| `Concept` | id, name, prerequisite ids | value object, encapsulation |
| `ConceptGraph` | add/lookup, acyclicity, prerequisites | composition, validation |
| `Student` | identity, owns a `LearningProfile` | composition |
| `LearningProfile` | `conceptId -> MasteryRecord` | encapsulation |
| `MasteryRecord` | mastery, confidence, last practice, decay | information expert |
| `Course` | owns resources, quizzes, concept set | composition |
| `LearningResource` | title, type, minutes, text, concepts | immutable record |
| `LearningGoal` | target concepts, target mastery, deadline | value object |
| `StudySession` | when, how long, which concepts | immutable record |
| `Question` | abstract grading contract | abstraction, polymorphism |
| `MultipleChoiceQuestion` | option-based grading | inheritance |
| `TrueFalseQuestion` | boolean grading | inheritance |
| `Quiz` | ordered questions, grading entry point | delegation |
| `QuizAttempt` | answers, score, accuracy, confidence | immutable result |
| `MasteryEngine` | attempt -> mastery update | single responsibility |
| `ProgressService` | effective mastery, unlock, goal progress | domain service |
| `RecommendationStrategy` | rank candidate next steps | strategy pattern |
| `RecommendationService` | combine strategies, limit results | composition |
| `Recommendation` | action, priority, reasons | explainability |
| `Reason` / `ReasonKind` | one tagged fact behind a recommendation | value objects, dedupe key |
| `WhatIfProjector` | simulate one correct answer without mutating state | pure service, reuse |
| `Projection` | before/after mastery plus what would unlock | immutable result |
| `AIService` | question generation, summary, coaching | interface |
| `SimulatedAIService` | deterministic template/keyword "AI" | polymorphism |
| `OfflineAIService` | curated fallback bank | graceful degradation |
| `ResilientAIService` | try primary, fall back, expose degraded state | decorator |
| `ToggleableAIService` | switch a provider off to rehearse an outage | decorator, testability |

**Testability decisions:** `Clock` and a seeded `Random` are injected, so decay
and generated questions are deterministic in tests.

---

## 4. Formulas (deliberately simple and testable)

```
correct answer:   m' = m + 0.30 * difficulty * (1 - m)
wrong answer:     m' = m - 0.35 * difficulty * m
study session:    m' = min(1, m_eff + 0.10 * min(1, minutes / 30))
effective:        m_eff = m * 0.5^(daysSincePractice / 21)
priority:         (1 - m_eff) * weight + goalBonus + unlockBonus + overdueBonus
goal progress:    mean over concepts of min(1, m_eff / target)
```

Quizzes start from the **effective** (decayed) mastery, not the stored peak: a
concept that decayed from 63% to 48% is updated from 48%, which is what the
student actually remembers. A correct answer given with LOW confidence is
marked **fragile** - right answer, shaky knowledge - and is the first thing to
review. A study session refreshes the decay clock and adds a small capped gain,
because reading is not the same as being tested.

Tests assert bounds and direction (stays in `[0,1]`, correct rises, wrong
falls, decay falls), plus one table-driven test with fixed inputs.

Unlock rule: a concept is unlocked when its own effective mastery is at least
the threshold, or when every prerequisite is. The first clause prevents a
regression where a well-known concept becomes "locked" because a prerequisite
decayed.

**Recommendation receipts.** Three strategies run independently - weakest
concept, prerequisite gap, and review due - and the service merges candidates
per concept. The stronger priority and action win, the shorter estimate wins,
and reasons are merged by `ReasonKind`, so the printed receipt states each fact
once. A never-practised concept is weighted lower than one the student has
already tried and is still weak at; otherwise a brand-new concept would outrank
a goal-blocking prerequisite. The what-if projection reuses the same
`MasteryEngine` formula and never mutates the student, so the promise and the
real update cannot drift apart.

**AI layer.** The app only knows the `AIService` interface. `SimulatedAIService`
turns resource prose into cloze and true/false items with a seeded `Random`,
and extracts a short summary by word frequency. `OfflineAIService` is a
hand-written bank that never throws. `ToggleableAIService` throws
`AIServiceException` when switched off, and `ResilientAIService` catches it and
falls back, exposing `isDegraded()` so the console can print
`[AI OFFLINE - using offline coach]`. The generated questions are real
`Question` objects, so they can be graded and move mastery exactly like the
seeded quizzes.

---

## 5. Build order

| # | Phase | Exit criteria | Status |
|---|-------|---------------|--------|
| 0 | Freeze scope | this document | done |
| 1 | Domain + UML | diagram answers "what owns what" | done |
| 2 | Walking skeleton | app compiles, runs, prints the map | done |
| 3 | Core mechanics | a quiz changes the map correctly | done |
| 4 | Intelligence | next-best-step is believable and explains itself | done |
| 5 | AI layer | outage scenario works on demand | done |
| 6 | CLI polish | output looks intentional | next |
| 7 | Tests | quiz, progress, recommendation areas covered | core done (89) |
| 8 | UML + report | every rubric line has evidence | planned |
| 9 | Rehearse | three scenarios run cold, no notes | planned |

---

## 6. Demo scenarios (must work at defense)

1. **Weak concept -> practice -> progress.** Amina opens the map, sees
   `SQL Joins` as WEAK, takes the joins quiz, mastery rises, `Subqueries`
   unlocks, and the next-best-step changes.
2. **Decay -> review.** After simulated time passes, a previously strong
   concept becomes "review due"; Compass recommends it over a lower but
   recently practiced one.
3. **AI unavailable.** Toggle the outage; request generated questions; the
   app shows `AI OFFLINE - using offline coach` and still returns questions.

---

## 7. Definition of done

- [ ] Three scenarios run from a clean start.
- [ ] Tests cover scoring, mastery bounds/decay, unlock boundaries,
      recommendation ordering, and AI fallback.
- [ ] UML matches the final code (regenerate from the `.puml`).
- [ ] Report explains: the mastery model, strategy trade-offs, how to add a
      question type, and how to plug in a real AI provider.
- [ ] No `TODO` left in shipped code paths.
- [ ] Every class has one clear responsibility; no god class.
