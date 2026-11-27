# Compass - Frozen Scope

**Course:** Object-Oriented Programming - Project 1, AI-Powered Personal Learning Assistant
**Deadline:** 2026-12-01
**Status:** Phase 2 complete (walking skeleton runs)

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
| `AIService` | question generation, summary, coaching | interface |
| `SimulatedAIService` | deterministic template/keyword "AI" | polymorphism |
| `OfflineAIService` | curated fallback bank | graceful degradation |
| `ResilientAIService` | try primary, fall back, expose degraded state | decorator |

**Testability decisions:** `Clock` and a seeded `Random` are injected, so decay
and generated questions are deterministic in tests.

---

## 4. Formulas (deliberately simple and testable)

```
correct answer:   m' = m + 0.30 * difficulty * (1 - m)
wrong answer:     m' = m - 0.35 * difficulty * m
effective:        m_eff = m * exp(-daysSincePractice / 21)
priority:         (1 - m_eff) * goalWeight + unlockBonus + overdueBonus
goal progress:    mean over concepts of min(1, m_eff / target)
```

Tests assert bounds and direction (stays in `[0,1]`, correct rises, wrong
falls, decay falls), plus one table-driven test with fixed inputs.

Unlock rule: a concept is unlocked when its own effective mastery is at least
the threshold, or when every prerequisite is. The first clause prevents a
regression where a well-known concept becomes "locked" because a prerequisite
decayed.

---

## 5. Build order

| # | Phase | Exit criteria |
|---|-------|---------------|
| 0 | Freeze scope | this document |
| 1 | Domain + UML | diagram answers "what owns what" |
| 2 | Walking skeleton | app compiles, runs, prints the map |
| 3 | Core mechanics | a quiz changes the map correctly |
| 4 | Intelligence | next-best-step is believable and explains itself |
| 5 | AI layer | outage scenario works on demand |
| 6 | CLI polish | output looks intentional |
| 7 | Tests | quiz, progress, recommendation areas covered |
| 8 | UML + report | every rubric line has evidence |
| 9 | Rehearse | three scenarios run cold, no notes |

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
