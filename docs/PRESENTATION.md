# Compass - 10-Minute Defense Presentation

**Length:** exactly 10:00
**Script:** 9 beats (title + 8), written out below
**Deck:** `presentation.html` - 12 projected frames, arrow keys to advance,
`N` toggles the speaker notes, `F` for fullscreen

> The deck splits beat 4 (the six OOP concepts) across three frames and adds a
> dedicated UML frame, because that is the slide the rubric cares about most.
> The beat timings below still govern the talk.

**Rule:** slides carry the structure, you carry the voice. Every "SAY" block is
written to be spoken at a normal pace; do not read it word-for-word, but do not
improvise the technical claims.

---

## Timing plan

| # | Slide | Time | Cumulative |
|---|-------|------|------------|
| 1 | Title and hook | 0:00-0:40 | 0:40 |
| 2 | The one idea | 0:40-1:30 | 1:30 |
| 3 | Architecture and UML | 1:30-2:40 | 2:40 |
| 4 | The six OOP concepts (emphasis) | 2:40-5:00 | 5:00 |
| 5 | Live demo: map -> recommendation -> quiz | 5:00-6:30 | 6:30 |
| 6 | Live demo: decay and review | 6:30-7:20 | 7:20 |
| 7 | Live demo: AI outage (required) | 7:20-8:40 | 8:40 |
| 8 | Tests and extensibility | 8:40-9:30 | 9:30 |
| 9 | Deliverables and close | 9:30-10:00 | 10:00 |

**Timing discipline:** if you are running long, cut Slide 6's explanation, never
Slide 7 (the outage scenario is an explicit requirement) and never Slide 4.

---

## Slide 1 - Title and hook (0:00-0:40)

**On screen:** *Compass - a concept-map study coach* / course name / team names.

**SAY (approx. 55 words):**
> Good morning. Our project is **Compass**, a study coach that answers the two
> questions most learning apps cannot: *what do you actually still know*, and
> *what is the single best thing to do next*. Everything Compass does comes from
> one model - a prerequisite graph of concepts whose mastery grows with practice
> and decays with time. In ten minutes I will show you that model, how it
> demonstrates every OOP concept from the brief, and three live scenarios
> including the AI outage.

---

## Slide 2 - The one idea (0:40-1:30)

**On screen:** the derivation table (Feature -> Where it comes from).

**SAY (approx. 110 words):**
> The brief asked for an AI-powered learning assistant. Instead of bolting
> features on, we built one model and derived everything from it.
>
> Progress is just average mastery over a course or goal. Unlocking is a
> threshold rule over prerequisites. Review is decay since the last practice.
> The recommendation is the lowest effective mastery, weighted by what it
> unlocks. The what-if projection is one simulated practice.
>
> That matters for explainability: because every number on screen comes from the
> same model, the app never has to invent a reason. The reasons you will see in
> a moment *are* the model's own fields.

**DO NOT:** start typing here. This slide is 50 seconds of framing.

---

## Slide 3 - Architecture and UML (1:30-2:40)

**On screen:** `docs/class-diagram.png` (open the PNG full-screen).

**SAY (approx. 130 words):**
> Here is the class diagram, generated from PlantUML, and it matches the code -
> we regenerate it after every structural change.
>
> The design is split by responsibility, not by feature. The `domain` package
> owns state: students, courses, resources, goals and the concept graph.
> `learning` owns the formulas - how a quiz or a study session changes mastery,
> and how time decays it. `recommendation` owns ranking. `ai` owns the provider
> abstraction. `cli` only formats and delegates; it holds no rules.
>
> Two details worth noticing on the diagram: the `Question` hierarchy on the
> left, and the `AIService` interface on the right with four implementations,
> two of which are decorators.

**POINT AT:** `Question -> MultipleChoiceQuestion / TrueFalseQuestion`; the
`AIService` box with `Simulated`, `Offline`, `Resilient`, `Toggleable`.

---

## Slide 4 - The six OOP concepts (2:40-5:00) **the emphasis slide**

**On screen:** six rows, each with a 3-line code excerpt. Keep the font large.

| Concept | Code to show | Where it lives |
|---------|--------------|----------------|
| Encapsulation | `private final Map<String, MasteryRecord> records;` / `records()` returns `Collections.unmodifiableMap(...)` / `MasteryRecord` clamps to `[0,1]` on every write | `LearningProfile`, `MasteryRecord`, `Student` (no setters) |
| Abstraction | `public abstract boolean isCorrect(String answer);` plus `correctAnswer()` and `render()` | `Question` |
| Inheritance | `MultipleChoiceQuestion extends Question` / `TrueFalseQuestion extends Question` - each owns only how an answer is interpreted | `domain.quiz` |
| Interfaces + polymorphism | `RecommendationStrategy` has 3 implementations; `AIService` has 4. `RecommendationService` runs whatever list it is given | `recommendation`, `ai` |
| Composition | `Student *-- LearningProfile`, `Course o-- LearningResource / Quiz`, `ResilientAIService o-- AIService (primary/fallback)` | everywhere, wired through constructors |
| Focused classes | `MasteryEngine` updates, `ProgressService` queries, `WhatIfProjector` simulates, `ConsoleApp` formats | separation of responsibilities |

**SAY (approx. 230 words, ~2:20 of speech):**
> Slide four is the one the rubric cares about most, so let me go through the six
> concepts and show you each one in the code.
>
> **Encapsulation.** No field in this project is public. `LearningProfile` keeps
> its map of mastery records private and hands back an unmodifiable view.
> `MasteryRecord` clamps mastery into zero-to-one on every write, so no caller
> can push it out of range. A `Student` has no setters at all - state only
> changes through behaviour.
>
> **Abstraction.** `Question` is abstract. It declares the three things every
> question must answer - is this answer correct, what is the correct answer, and
> how do I render myself - and it owns the shared identity, prompt, concept and
> difficulty.
>
> **Inheritance.** `MultipleChoiceQuestion` and `TrueFalseQuestion` extend it.
> Each one implements only the grading hook; nothing else is duplicated.
>
> **Interfaces and polymorphism.** `RecommendationStrategy` has three
> implementations, and `RecommendationService` runs whichever list it is handed -
> adding a fourth strategy is one class and one line. `AIService` has four
> implementations. The console holds the interface, so it cannot tell whether an
> answer came from the simulated provider or the offline bank. That is
> polymorphism doing real work, not decoration.
>
> **Composition.** A student *has a* profile, a course *has* resources and
> quizzes, the resilient AI service *has* a primary and a fallback. Everything
> is wired through constructors with null-checks; nothing reaches into another
> object's internals.
>
> **Focused classes.** Finally, responsibilities are separated: `MasteryEngine`
> updates, `ProgressService` queries, `WhatIfProjector` simulates without
> mutating, and `ConsoleApp` only formats. There is no god class.

**IF TIME IS SHORT:** keep encapsulation, inheritance, interfaces and
composition; compress abstraction and focused classes to one sentence each.

---

## Slide 5 - Live demo: map -> recommendation -> quiz (5:00-6:30)

**On screen:** the running console (`.\scripts\run.ps1`).

**Keystrokes:** `1` then `5` then `3` `1` `2` `true` `1` `high` then `5` again.

**SAY (approx. 165 words):**
> Now the live application. This first screen is the knowledge map - it is the
> model rendered. Notice SQL Joins at forty-eight percent, marked *weak* and
> *review due*, and Subqueries locked because it needs SQL Joins at sixty
> percent.
>
> Option five is the recommendation with a receipt. It says: close the
> prerequisite gap on SQL Joins - mastery forty-eight percent, needs sixty,
> blocking Subqueries and Query Optimization, part of your goal, decayed from
> sixty-three percent. And then a projection: answer one medium question
> correctly and you go to seventy-nine percent, which unlocks Subqueries.
>
> That is requirement four - recommendations - and it is explainable because the
> reasons are model fields.
>
> Now I take the joins quiz, answer all three correctly with high confidence.
> Watch: forty-eight percent to ninety-four percent, and *Subqueries* unlocks.
> I ask for a recommendation again, and it has changed - because the model
> changed. Same screen, different data.

**WATCH FOR:** the mastery line `48% -> 94%` and `Unlocked: Subqueries`.

---

## Slide 6 - Live demo: decay and review (6:30-7:20)

**Keystrokes:** `1` (point at `review due (was 63%)` and `(was 34%)`), then `5`.

**SAY (approx. 95 words):**
> The second scenario is decay. Three concepts were practised days ago, and the
> map shows them as *review due* - SQL Joins was sixty-three percent and is now
> forty-eight, Indexing was thirty-four and is now twenty-three.
>
> This is not a separate feature; it is the forgetting curve in the model, a
> twenty-one-day half-life. The recommendation explains the decay in relative
> terms and the days since practice, so a concept that fell a lot outranks one
> that barely moved.

**IF SHORT ON TIME:** show the map only, one sentence of explanation, move on.

---

## Slide 7 - Live demo: AI unavailable (7:20-8:40) **required scenario**

**Keystrokes:** `7` (outage on) -> `6` `2` `2` (generate questions) -> answer
`b` `true` `false` `high` -> `7` (outage off) -> `6` `2` `2` again.

**SAY (approx. 160 words):**
> This is the scenario the brief explicitly requires: the AI service must fail
> gracefully.
>
> I switch the outage on - the menu now reads *offline*. I ask the coach to
> generate practice questions for the joins resource. The simulated provider
> throws an `AIServiceException`, `ResilientAIService` catches it and falls back
> to a hand-written offline bank, and the screen prints **AI OFFLINE - using
> offline coach**.
>
> Crucially, the lesson does not stop: we still get a three-question set, I can
> answer it, it grades, and it moves mastery exactly like any other quiz -
> because they are the same `Question` objects.
>
> The console only knows the `AIService` interface, so this outage required zero
> changes anywhere else. I switch it off and the simulated provider answers
> again, marked *online*.

**SHOW:** the `[AI OFFLINE - using offline coach]` line, then the same line
reading `[AI ONLINE - simulated provider]` after toggling back.

---

## Slide 8 - Tests and extensibility (8:40-9:30)

**On screen:** the test summary, then the extensibility bullets.

```
[        89 tests found           ]
[        89 tests successful      ]
[         0 tests failed          ]
```

**SAY (approx. 115 words):**
> Eighty-nine tests across thirteen test classes, all green. They cover quiz
> scoring, mastery bounds, the half-life decay, unlock boundaries including the
> exact threshold, recommendation ordering and merging, the what-if projection,
> generated questions, and the AI fallback.
>
> Two things make them reliable: the `Clock` and the random seed are injected,
> so decay and generated questions are fixed values, and we assert edge cases
> deliberately - empty text, non-positive counts, unknown concepts, blank
> answers that must be wrong but never throw.
>
> Extensibility: add a question type by extending `Question`; add a strategy by
> implementing `RecommendationStrategy`; add a real AI by implementing
> `AIService` and wrapping it in `ResilientAIService`. Nothing else changes.

---

## Slide 9 - Deliverables and close (9:30-10:00)

**On screen:** checklist.

- UML class diagram (PNG + SVG + PlantUML source)
- Application: courses, resources, quizzes, sessions, progress, recommendations
- Three scenarios demonstrated, including AI unavailable
- 89 tests for quiz scoring, progress and recommendation behaviour
- Short report covering the design and how to add an AI provider or question type

**SAY (approx. 65 words):**
> To close, here is what we are submitting: the UML diagram generated from
> source, the application covering every core requirement, the three required
> scenarios, eighty-nine tests, and a short report that explains the design
> decisions and how to add another AI provider or question type.
>
> The one idea we would ask you to remember: one model - a prerequisite graph
> with decaying mastery - and everything else is derived from it, including the
> explanation. Thank you; we are happy to take questions.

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
| OOP design and UML | 25% | Slide 3 (diagram), Slide 4 (responsibility split) |
| Correct implementation and functionality | 25% | Slides 5-7 (live demos) |
| Inheritance, polymorphism, interfaces, composition | 20% | Slide 4 (six concepts with code) |
| Testing and edge cases | 15% | Slide 8 (89 tests, injected clock/seed, edge cases) |
| Extensibility, code quality, documentation | 15% | Slide 8 (extension points), Slide 9 (report) |

## Appendix C - Likely questions

- **Is the AI real?** No - simulated on purpose, behind `AIService`, with an
  offline fallback. A real API is a drop-in implementation.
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
Get-Content .\deliverables\Tests\test-results.txt | Select-String "tests (found|successful|failed)"
```
