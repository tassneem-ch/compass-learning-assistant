# Compass - Project Report

**Course:** Object-Oriented Programming - Project 1, AI-Powered Personal Learning Assistant
**Project:** Compass, a concept-map study coach
**Team:** Tasnim Cherif, Mohamed Amine Saidi
**Date:** 2026-12-01

---

## 1. The problem and the one idea

Most study apps report a score: "you got 60%". That number hides the two things
a learner actually needs to know: *what do I really still know*, and *what is
the single best thing to do next*.

Compass answers those two questions from one model, executed deeply rather than
a long feature list:

> A prerequisite graph of concepts, each with a mastery score that grows with
> practice and decays with time. Every feature is derived from that model.

That single decision is what makes the project original. Progress, unlocking,
review reminders, recommendations and the what-if projection are not separate
features bolted on; they are different views of the same graph.

| Feature | Derived from the model |
|---------|------------------------|
| Progress | mean effective mastery over a course or goal |
| Recommendation | lowest effective mastery, weighted by what it unlocks |
| Unlock mechanic | every prerequisite above the threshold, or the concept itself known |
| Spaced review | decay since the last practice |
| What-if projection | simulate one correct answer on a concept |
| Explainability | the reasons *are* the model's own fields |

The application is a console app, written in plain Java with no external
libraries except a vendored JUnit console launcher for tests.

---

## 2. The mastery model

Mastery is a number in `[0, 1]`. The stored value is the mastery at the moment
of the last practice; forgetting is applied on top of it, so a quiz result is
never destroyed by time passing.

```
correct answer:   m' = m + 0.30 * difficulty * (1 - m)
wrong answer:     m' = m - 0.35 * difficulty * m
study session:    m' = min(1, m_eff + 0.10 * min(1, minutes / 30))
effective:        m_eff = m * 0.5 ^ (daysSincePractice / 21)
```

Design choices and why they matter:

- **Gain is asymptotic.** Correct answers approach 1 but never pass it, so the
  same action early in learning moves mastery much more than later. Wrong
  answers subtract proportionally to current mastery, so a strong concept is
  not wiped out by one slip.
- **True half-life decay.** After 21 days, effective mastery is exactly half of
  the stored value; after 42 days, a quarter. This is easy to state, easy to
  test, and easy to explain at a demo.
- **Quizzes start from effective mastery, not the stored peak.** A concept that
  decayed from 63% to 48% is updated from 48% - that is what the student
  actually remembers.
- **Study sessions are weaker than quizzes.** Reading refreshes the decay clock
  and adds a small capped gain; being tested moves mastery much more. The model
  encodes the pedagogy instead of hiding it.
- **Fragile knowledge.** A correct answer given with LOW confidence is right but
  shaky. It is flagged, surfaced on the map, and is the first thing the coach
  mentions.
- **Unlock rule.** A concept is unlocked when its own effective mastery is at
  least the threshold, *or* when every prerequisite is. The first clause stops a
  well-known concept from becoming "locked" just because a prerequisite decayed.

All formulas live in `MasteryRecord`, `MasteryEngine` and `ProgressService`, and
are covered by table-driven tests with fixed inputs.

---

## 3. Object-oriented design

The UML class diagram below (source: `class-diagram.puml`, rendered to PNG and
SVG) matches the final code and is organised into eight packages: `domain`,
`domain.quiz`, `learning`, `recommendation`, `ai`, `data`, `cli` and `util`,
with `App` as the entry point.

Reading it in three zones: on the left, `domain` - students, mastery records and
the concept graph. In the middle, `learning` and `recommendation` - the formulas
and the ranking. On the right, `ai` - one `AIService` interface with four
implementations, two of which are decorators.

![UML class diagram - Compass](class-diagram.png)

The diagram uses five UML relationship types, each with a distinct meaning:

| Arrow | Relationship | Example |
|-------|--------------|---------|
| solid line, hollow triangle | **Generalization** (inheritance) | `Question` to `MultipleChoiceQuestion` |
| dashed line, hollow triangle | **Realization** (implements) | `AIService` to `SimulatedAIService` |
| filled diamond | **Composition** (owned, shared lifetime) | `Student` to `LearningProfile` |
| hollow diamond | **Aggregation** (shared, outlives owner) | `Course` to `Quiz` |
| dashed arrow | **Dependency** (uses, does not hold) | `Quiz` to `QuizAttempt` |

### Encapsulation

Mutable state is private and only reachable through behaviour.
`LearningProfile` keeps `conceptId -> MasteryRecord` private and exposes records
read-only; `MasteryRecord` clamps mastery into `[0, 1]` on every write; `Course`
owns its concepts, resources and quizzes through `add…` methods and returns
unmodifiable views. A `Student` has no public setters - the profile is reached
through composition.

### Abstraction

`Question` is abstract. It owns identity, prompt, concept and difficulty, and
declares the three things every question must answer: `isCorrect`,
`correctAnswer` and `render`. `AIService` and `RecommendationStrategy` are
interfaces that hide the implementation the rest of the app depends on.

### Inheritance

`MultipleChoiceQuestion` and `TrueFalseQuestion` extend `Question`. Each owns
only how an answer is interpreted; shared behaviour stays in the base class.
This is the template-method idea in its smallest useful form.

### Interfaces and polymorphism

- `Question` subclasses are graded through the base type, so `Quiz` never needs
  to know which kind it holds.
- `RecommendationStrategy` has three implementations
  (`WeakestConceptStrategy`, `PrerequisiteGapStrategy`, `ReviewDueStrategy`),
  and `RecommendationService` runs whichever list it is given.
- `AIService` has four implementations, including two decorators. The console
  holds an `AIService` and cannot tell whether the answer came from the
  simulated provider or the offline bank.

### Composition

`Student` *has a* `LearningProfile`; `Course` *has* resources and quizzes;
`RecommendationService` *has* strategies; `ResilientAIService` *has* a primary
and a fallback. No class reaches into another's internals; everything is wired
through constructors with `Objects.requireNonNull`.

---

## 4. Recommendations, receipts and what-if

The recommendation layer is where the project earns its "AI-powered" label
without calling a model.

Three strategies run independently:

1. **Weakest concept** - the unlocked concept with the lowest effective mastery,
   skipping concepts that are already strong unless they have decayed.
2. **Prerequisite gap** - an *unlocked* prerequisite that is holding other
   concepts shut. A gap that blocks a goal concept outranks one that does not.
3. **Review due** - practised concepts whose mastery has decayed enough to
   matter, ranked by the *relative* size of the decay.

`RecommendationService` merges candidates per concept. The stronger priority and
action win, the shorter estimate wins, and reasons are merged by `ReasonKind`
(`MASTERY`, `DECAY`, `GOAL`, `BLOCKING`, `NEW`). This is why the printed receipt
reads as one coherent argument instead of two overlapping ones:

```
1) Close prerequisite gap "SQL Joins"  (~20 min)
   why:
     - mastery 48% - needs 60% to unlock
     - blocking Subqueries, Query Optimization
     - part of your goal: Be ready for the databases exam
     - decayed from 63% to 48% (8 days since practice)
   if you answer one medium question correctly:
     48% -> 79% (+31), unlocks Subqueries
```

A never-practised concept is weighted lower than one the student has tried and
is still weak at; otherwise a brand-new concept would outrank a goal-blocking
prerequisite. This was a real bug found on the first run and fixed by weighting.

The **what-if projection** reuses `MasteryEngine.masteryAfterCorrectAnswer`, the
same public formula the real update uses. It never mutates the student. The
promise on screen and the eventual update cannot drift apart, and
`conceptsUnlockedBy` reports only direct dependents, so the receipt never
over-promises a deep unlock.

---

## 5. The AI layer

The rest of the app only knows `AIService`:

```java
List<Question> generateQuestions(LearningResource resource, int count);
String summarize(LearningResource resource);
String coachInsight(Student student);
```

- **`SimulatedAIService`** is the deterministic "AI". It splits resource prose
  into sentences, generates cloze multiple-choice items and true/false items
  from the text, and extracts a short summary by word frequency. A seeded
  `Random` makes every run reproducible, which is what lets tests assert exact
  prompts and answer keys. False statements are produced by a small, ordered set
  of swaps (`every -> no`, `is -> is not`, `faster -> slower`, …) so the result
  stays grammatical.
- **`OfflineAIService`** is a hand-written bank keyed by concept. It never
  touches the network and never throws, so an outage degrades quality instead of
  stopping the lesson.
- **`ResilientAIService`** is a decorator: it tries the primary provider and
  falls back on `AIServiceException`, exposing `isDegraded()`.
- **`ToggleableAIService`** is a decorator with a switch. Flipping it off makes
  every call throw `AIServiceException`, exactly as an unreachable provider
  would.

Generated questions are real `Question` objects, so the console can run them
through the existing quiz flow: they are graded, they update mastery, and they
can unlock concepts - no special-casing anywhere.

---

## 6. Testing and edge cases

`scripts/test.ps1` compiles the main sources, compiles 13 test classes and runs
them with the vendored JUnit 5 console launcher. **89 tests, all green.**

Coverage by area:

| Area | Example assertions |
|------|--------------------|
| Mastery bounds | never leaves `[0, 1]`, correct rises, wrong falls |
| Decay | one half-life halves, two half-lives quarter, future practice does not decay |
| Unlock boundary | inclusive at exactly the threshold, known concept stays unlocked |
| Quiz grading | letters, numbers and words accepted; blank/malformed answers are wrong, never an exception |
| Recommendation merge | two strategies on one concept merge; the same `ReasonKind` is not repeated |
| Recommendation ordering | goal-blocking prerequisite ranks first; locked concepts are never recommended |
| What-if projection | `0.5 -> 0.8`, reports the unlock, and does not mutate the student |
| AI generation | same seed reproduces the same questions; every generated answer grades correct |
| AI fallback | toggled-off provider triggers the offline bank and sets the degraded flag |

Determinism is deliberate: `Clock` and seeded `Random` are injected, so dates
and generated questions are fixed in tests. Edge cases include empty text,
non-positive counts, unknown concepts, never-practised concepts, null answer
maps and out-of-range inputs.

---

## 7. Demo scenarios

1. **Weak concept -> practice -> progress.** Amina opens the map and sees
   `SQL Joins` as WEAK. She takes the joins quiz, mastery rises from 48% to 94%,
   `Subqueries` unlocks, and the next-best-step changes.
2. **Decay -> review.** After time passes, a previously strong concept becomes
   "review due"; Compass recommends it over a lower but recently practised one,
   and `ReviewDueStrategy` explains the decay.
3. **AI unavailable.** The presenter toggles the outage, asks for generated
   questions, and the console prints `[AI OFFLINE - using offline coach]` while
   still returning a gradeable question set.

---

## 8. Extensibility

The design is meant to be extended without editing what already works:

- **New question type** - extend `Question`, implement three methods; `Quiz`
  and the mastery engine need no change.
- **New recommendation strategy** - implement `RecommendationStrategy` and add
  it to `RecommendationService.withDefaults()`.
- **A real AI provider** - implement `AIService` with an HTTP client and wrap it
  in `ResilientAIService(real, offline)`. Nothing else changes.
- **New text-processing AI** - the seeded generator is one implementation; a
  better one is a drop-in replacement.

---

## 9. Trade-offs and limitations

- The "AI" is simulated on purpose. It is honest about it, deterministic and
  free, and the interface is shaped so a real provider can replace it.
- Mastery is a single scalar per concept. It cannot express partial
  understanding, but it keeps the model explainable and testable.
- Generated questions are template-based and can be grammatically plain; they
  are reading checks, not a substitute for a human-authored quiz.
- No GUI, database or authentication, per the frozen scope; these would add
  risk without addressing the rubric.

---

## 10. How to run

```powershell
.\scripts\build.ps1     # compile main sources to out/
.\scripts\run.ps1       # start the console app
.\scripts\test.ps1      # compile and run the JUnit suite
```

## 11. Rubric map

| Rubric line | Where to look |
|-------------|---------------|
| OOP design / UML (25%) | `docs/class-diagram.png`, section 3 |
| Implementation (25%) | `src/main/java/com/compass`, sections 2-5 |
| Inheritance / polymorphism / interfaces / composition (20%) | `Question`, `RecommendationStrategy`, `AIService`, decorators, section 3 |
| Testing / edge cases (15%) | `src/test/java`, section 6 |
| Extensibility / quality / docs (15%) | `docs/SCOPE.md`, `docs/REPORT.md`, section 8 |
