# Compass - 10-Minute Defense Presentation

**Length:** exactly 10:00
**Script:** 14 beats, written out below
**Deck:** `presentation.html` - 14 projected frames, arrow keys to advance,
`N` toggles the speaker notes, `F` for fullscreen

> **Weighting:** the rubric gives 45% to OOP design and OOP concepts combined
> (25% + 20%), against 25% implementation, 15% testing and 15% quality/docs.
> The talk follows that ratio: slides 3-10 are design and concepts (5:05 of the
> 10:00), slides 11-12 are the live demo (1:45), slide 13 is tests (0:35).
> The three required scenarios are all still demonstrated - just efficiently.

**Rule:** slides carry the structure, you carry the voice. Every "SAY" block is
written to be spoken at a normal pace; do not read it word-for-word, but do not
improvise the technical claims.

---

## Timing plan

| # | Slide | Time | Cumulative |
|---|-------|------|------------|
| 1 | Title and hook | 0:00-0:35 | 0:35 |
| 2 | The one idea | 0:35-1:10 | 1:10 |
| 3 | Architecture: eight packages, no god class | 1:10-2:00 | 2:00 |
| 4 | UML class diagram | 2:00-2:50 | 2:50 |
| 5 | Class relationships: the five arrows | 2:50-3:45 | 3:45 |
| 6 | Encapsulation | 3:45-4:25 | 4:25 |
| 7 | Abstraction | 4:25-5:00 | 5:00 |
| 8 | Inheritance | 5:00-5:40 | 5:40 |
| 9 | Interfaces and polymorphism | 5:40-6:25 | 6:25 |
| 10 | Composition | 6:25-7:05 | 7:05 |
| 11 | Demo: map -> recommendation -> quiz -> decay | 7:05-8:00 | 8:00 |
| 12 | Demo: AI unavailable (required) | 8:00-8:50 | 8:50 |
| 13 | Tests and extensibility | 8:50-9:25 | 9:25 |
| 14 | Deliverables and close | 9:25-10:00 | 10:00 |

**Timing discipline:** if you are running long, cut the explanation on Slide 11,
never Slide 12 (the outage scenario is an explicit requirement) and never
Slides 4-10 (45% of the rubric).

---

## Slide 1 - Title and hook (0:00-0:35)

**On screen:** *Compass - a concept-map study coach* / course name / team names.

**SAY (approx. 78 words):**
> Good morning. Our project is **Compass**, a study coach that answers the two
> questions most learning apps cannot: *what do you actually still know*, and
> *what is the single best thing to do next*. Everything Compass does comes from
> one model - a prerequisite graph of concepts whose mastery grows with practice
> and decays with time. In ten minutes I will show you that model, the
> object-oriented design behind it, and three live scenarios including the AI
> outage.

---

## Slide 2 - The one idea (0:35-1:10)

**On screen:** the derivation table (Feature -> Where it comes from).

**SAY (approx. 85 words):**
> The brief asked for an AI-powered learning assistant. Instead of bolting
> features on, we built one model and derived everything from it.
>
> Progress is just average mastery. Unlocking is a threshold rule over
> prerequisites. Review is decay since your last practice. The recommendation is
> the lowest mastery, weighted by what it unlocks. The projection is one
> simulated answer.
>
> Because every number on screen comes from the same model, the app never has to
> invent a reason - the reasons you will see *are* the model's own fields.

**DO NOT:** start typing here. This slide is 35 seconds of framing.

---

## Slide 3 - Architecture: eight packages, no god class (1:10-2:00)

**On screen:** the six package cards (domain, learning, recommendation, ai,
cli, data/util).

**SAY (approx. 100 words):**
> Here is how the code is organised: eight packages, each with one
> responsibility.
>
> `domain` owns state - students, courses, goals and the concept graph.
> `domain.quiz` owns the question hierarchy. `learning` owns the formulas: how a
> quiz changes mastery and how time decays it. `recommendation` owns ranking.
> `ai` owns the provider abstraction. `data` seeds the sample world. `cli` only
> formats and delegates - it holds no rules. `util` has two small helpers.
>
> The thing to notice: there is **no god class**. Each package can be understood
> and tested on its own - which is exactly why `MasteryEngine` can update while
> `ProgressService` queries without either knowing how the other is wired.

**KEY LINE:** say "no god class" out loud - it is a rubric phrase.

---

## Slide 4 - UML class diagram (2:00-2:50)

**On screen:** `class-diagram.png` (the PNG frame).

**SAY (approx. 95 words):**
> This is the class diagram, generated from PlantUML, and it matches the code -
> we regenerate it after every structural change, so it is never stale.
>
> Read it in three zones. On the left, the `domain` package: students, mastery
> records, the concept graph. In the middle, `learning` and `recommendation`:
> the formulas and the ranking. On the right, the `ai` package - one interface
> with four implementations, two of which are decorators.
>
> Two details to point at: the `Question` hierarchy at the bottom left, and the
> `AIService` box at the top right.

**POINT AT:** `Question -> MultipleChoiceQuestion / TrueFalseQuestion`;
the `AIService` box with `Simulated`, `Offline`, `Resilient`, `Toggleable`.

---

## Slide 5 - Class relationships: the five arrows (2:50-3:45) **key slide**

**On screen:** the relationship legend table.

| UML arrow | Means | Example from our code |
|-----------|-------|------------------------|
| `A ──▶ B` hollow triangle | **Generalization** (inheritance) | `Question` to `MultipleChoiceQuestion` |
| `A - - ▶ B` hollow triangle | **Realization** (implements) | `AIService` to `SimulatedAIService` |
| `◆` filled diamond | **Composition** (owned, shared lifetime) | `Student` to `LearningProfile` |
| `◇` hollow diamond | **Aggregation** (shared, outlives) | `Course` to `Quiz` |
| `⇢` dashed arrow | **Dependency** (uses, does not hold) | `Quiz` to `QuizAttempt` |

**SAY (approx. 125 words):**
> Now the part an OOP course cares about most: **the relationships**. The
> diagram uses exactly five UML arrow types, and each one means something
> different.
>
> **Generalization** - the solid line with a hollow triangle - is inheritance:
> `Question` to `MultipleChoiceQuestion`.
>
> **Realization** - dashed, same triangle - is an interface being implemented:
> `AIService` to its four providers.
>
> **Composition** - the filled diamond - means ownership with a shared lifetime:
> a `Student` owns its `LearningProfile`; delete the student and the profile
> goes with it.
>
> **Aggregation** - the hollow diamond - is weaker: a `Course` *has* quizzes, but
> a quiz survives the course.
>
> **Dependency** - the dashed arrow - is "uses but does not hold": `Quiz` creates
> a `QuizAttempt` and does not keep it.

**IF ASKED "why does this matter?":** because choosing the right arrow is the
design decision. Composition means you cannot accidentally share a profile
between two students; aggregation means you can reuse a quiz in two courses.

---

## Slide 6 - Encapsulation (3:45-4:25)

**On screen:** three code excerpts: `LearningProfile`, `MasteryRecord`,
`Student`.

**SAY (approx. 80 words):**
> **Encapsulation** first. No field in this project is public.
>
> `LearningProfile` keeps its map of mastery records `private` and hands back an
> unmodifiable view - callers can read, never write. `MasteryRecord` clamps
> mastery into zero-to-one *on every write*, so no caller can push it out of
> range. And a `Student` has no setters at all: state only changes through
> behaviour.
>
> That is encapsulation doing real work - the invariant is enforced where the
> data lives, not in every caller.

---

## Slide 7 - Abstraction (4:25-5:00)

**On screen:** the `Question` abstract class excerpt.

**SAY (approx. 72 words):**
> **Abstraction.** `Question` is an abstract class. It declares the three things
> every question must answer - `isCorrect`, `correctAnswer`, `render` - and it
> owns everything shared: identity, prompt, concept and difficulty.
>
> Everything above it works against that contract. `Quiz.grade()` walks a list
> of `Question` objects and never once asks what kind they are. The complexity
> is hidden behind one small contract.

---

## Slide 8 - Inheritance (5:00-5:40)

**On screen:** the two subclasses side by side.

**SAY (approx. 78 words):**
> **Inheritance.** `MultipleChoiceQuestion` and `TrueFalseQuestion` both extend
> `Question`.
>
> Each implements *only* the grading hook - the multiple-choice class knows
> about option indexes, the true/false class knows about a boolean. Nothing else
> is duplicated: identity, rendering and concept tagging all stay in the base.
>
> And because `Quiz` grades through the base type, adding a third question type
> later means one new class - not another `if`-chain.

---

## Slide 9 - Interfaces and polymorphism (5:40-6:25)

**On screen:** the two interface families (`RecommendationStrategy` x3,
`AIService` x4).

**SAY (approx. 92 words):**
> **Interfaces and polymorphism** - this is where the design earns its marks.
>
> `RecommendationStrategy` has three implementations: weakest concept,
> prerequisite gap, review due. `RecommendationService` runs whichever list it
> is handed and merges the results. Adding a fourth strategy is one class and one
> registration line.
>
> `AIService` has four implementations. The console holds the *interface*, so it
> genuinely cannot tell whether an answer came from the simulated provider or the
> offline bank.
>
> That is polymorphism doing real work, not decoration: the same call takes a
> different path at runtime, and nothing above it changes.

---

## Slide 10 - Composition (6:25-7:05)

**On screen:** the three composition arrows + constructor wiring.

**SAY (approx. 80 words):**
> **Composition**, the last of the six. Objects own objects: a `Student` *has
> a* `LearningProfile`, a `Course` *has* resources and quizzes, and
> `ResilientAIService` *has* a primary and a fallback provider.
>
> Everything is wired through constructors with null-checks - no class reaches
> into another's internals, and you swap a dependency by passing a different one.
>
> It is also how the decorators work: `ResilientAIService` does not know *how*
> the primary fails, only that it holds one.

---

## Slide 11 - Demo: map -> recommendation -> quiz -> decay (7:05-8:00)

**On screen:** the running console (`.\scripts\run.ps1`).

**Keystrokes:** `1` then `5` then `3` `1` `2` `true` `1` `high` then `5` again.

**SAY (approx. 105 words):**
> Three scenarios, one and a half minutes. First: the map *is* the model
> rendered. SQL Joins at forty-eight percent, weak and review due; Subqueries
> locked because it needs SQL Joins at sixty.
>
> Option five gives the recommendation *with a receipt*: close the prerequisite
> gap, blocking Subqueries and Query Optimization, part of your goal, decayed
> from sixty-three percent - and a projection to seventy-nine, which unlocks
> Subqueries.
>
> Now I take the joins quiz, three correct with high confidence: forty-eight to
> ninety-four, and Subqueries unlocks. Ask again and the recommendation has
> changed, because the model changed.
>
> And the decay is right there on the same screen - Indexing *was* thirty-four,
> now twenty-three.

**WATCH FOR:** `48% -> 94%`, `Unlocked: Subqueries`, `was 34%` on the map.

---

## Slide 12 - Demo: AI unavailable (8:00-8:50) **required scenario**

**Keystrokes:** `7` (outage on) -> `6` `2` `2` (generate questions) -> answer
`b` `true` `false` `high` -> `7` (outage off) -> `6` `2` `2` again.

**SAY (approx. 95 words):**
> The scenario the brief explicitly requires: the AI service must fail
> gracefully.
>
> I switch the outage on - the menu reads offline. I ask the coach to generate
> practice questions; the simulated provider throws `AIServiceException`,
> `ResilientAIService` catches it and falls back to a hand-written offline bank,
> and the screen prints **AI OFFLINE - using offline coach**.
>
> The lesson does not stop: three questions still appear, still grade, still
> move mastery - because they are the same `Question` objects. The console only
> knows the interface, so the outage required zero changes anywhere else. Toggle
> back, and the simulated provider answers again, marked online.

**SHOW:** the `[AI OFFLINE - using offline coach]` line, then `[AI ONLINE -
simulated provider]` after toggling back.

---

## Slide 13 - Tests and extensibility (8:50-9:25)

**On screen:** the test summary, then the three extension points.

```
[        89 tests found           ]
[        89 tests successful      ]
[         0 tests failed          ]
```

**SAY (approx. 78 words):**
> Eighty-nine tests across thirteen classes, all green - covering quiz scoring,
> mastery bounds, the half-life decay, unlock boundaries at exactly the
> threshold, recommendation merging, and the AI fallback. They are reliable
> because the `Clock` and the random seed are injected, so time and randomness
> are fixed values.
>
> Extensibility: a new question type means extending `Question`. A new strategy
> means implementing `RecommendationStrategy`. A real AI means implementing
> `AIService` and wrapping it in `ResilientAIService`. Nothing else changes.

---

## Slide 14 - Deliverables and close (9:25-10:00)

**On screen:** checklist.

- UML class diagram (PNG + PlantUML source)
- Application: courses, resources, quizzes, sessions, progress, recommendations
- Three scenarios demonstrated, including AI unavailable
- 89 tests for quiz scoring, progress and recommendation behaviour
- Short report covering the design and how to add an AI provider or question type

**SAY (approx. 65 words):**
> To close, here is what we are submitting: the UML diagram generated from
> source, the application covering every core requirement, the three required
> scenarios, eighty-nine tests, and a short report explaining the design
> decisions and how to add another AI provider or question type.
>
> The one idea to remember: one model - a prerequisite graph with decaying
> mastery - and everything else, including the explanation, is derived from it.
> Thank you; we are happy to take questions.

---

## Appendix A - Brief requirements -> where they are satisfied

| Brief item | Where |
|------------|-------|
| Manage students, courses, goals, resources | `Student`, `Course`, `LearningGoal`, `LearningResource`, menu `2` |
| Quizzes with different question types, answers and scores | abstract `Question`, `MultipleChoiceQuestion`, `TrueFalseQuestion`, `Quiz`, `QuizAttempt`, menu `3` |
| Study sessions and progress toward goals | `StudySession`, `MasteryEngine.applyStudySession`, goal bar on the map, menu `4` |
| Recommendations for resources or next study activities | `RecommendationStrategy` x3 + `RecommendationService`, menu `5` |
| `AIService` that generates questions or summarizes | `AIService`, `SimulatedAIService`, menu `6` |
| Handle unavailable AI gracefully, simulated responses | `OfflineAIService`, `ResilientAIService`, `ToggleableAIService`, menu `7` |
| Core classes named in the brief | all present in `com.compass.domain` |
| Abstract `Question` with MC and TF | `domain.quiz` |
| `AIService` with `SimulatedAIService` (API optional) | `com.compass.ai` |
| `RecommendationStrategy` / `RecommendationService` | `com.compass.recommendation` |
| Composition: courses with resources/quizzes, students with progress | `Course`, `Student` / `LearningProfile` |

## Appendix B - Rubric map

| Criterion | Weight | Evidence in this talk |
|-----------|--------|------------------------|
| OOP design and UML | 25% | Slide 3 (package split), Slide 4 (diagram), Slide 5 (five relationship types) |
| Inheritance, polymorphism, interfaces, composition | 20% | Slides 6-10 (one slide per concept, with code) |
| Correct implementation and functionality | 25% | Slides 11-12 (live demos, all three scenarios) |
| Testing and edge cases | 15% | Slide 13 (89 tests, injected clock/seed, edge cases) |
| Extensibility, code quality, documentation | 15% | Slide 3 (no god class), Slide 13 (extension points), Slide 14 (report) |

## Appendix C - Likely questions

- **Is the AI real?** No - simulated on purpose, behind `AIService`, with an
  offline fallback. A real API is a drop-in implementation.
- **What is the difference between aggregation and composition here?**
  Composition (`Student` / `LearningProfile`) means the part cannot exist without
  the whole; aggregation (`Course` / `Quiz`) means the quiz can be reused in
  another course.
- **Why does mastery decay?** So "review due" is a derived fact, not a feature.
- **What if a prerequisite decays and locks a concept you already know?** It
  cannot: the unlock rule also passes when the concept's own mastery is above
  the threshold.
- **How do you test time and randomness?** `Clock` and `Random` are injected.
- **Why two decorators on `AIService`?** `Toggleable` simulates the outage,
  `Resilient` adds the fallback; each has one job.
- **Why records?** `LearningResource`, `Recommendation`, `Reason`, `Projection`
  are immutable values; records give equals/hashCode and compact constructors
  that validate.
- **Isn't this over-engineered?** Every class maps to a line in the brief - the
  abstract `Question`, the `AIService` interface, the recommendation strategy,
  the AI-failure scenario. We traded a few extra classes for a design that is
  testable and extensible.
- **What would you add next?** JSON persistence, a GUI (the console only
  formats), or a real provider.

## Appendix D - Backup commands

If the interactive terminal misbehaves, paste these; output is identical.

```powershell
# Scenario 1: map, recommendation, quiz, recommendation again
@('5','3','1','2','true','1','high','5','0') | java -cp out com.compass.App

# Scenario 2: decay and review
@('1','5','0') | java -cp out com.compass.App

# Scenario 3: AI outage, offline questions, recovery
@('7','6','2','2','b','true','false','high','0','0') | java -cp out com.compass.App
```

Test summary on screen if you cannot run the suite live:

```powershell
Select-String -Path .\deliverables\test-results.txt -Pattern "tests (found|successful|failed)"
```
