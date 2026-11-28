# Compass - a concept-map study coach

Compass is a console Java application for the OOP course project
(*AI-Powered Personal Learning Assistant*). It models learning as a graph of
concepts whose mastery grows with practice and decays with time, then
recommends the single best next study step and explains why.

> The full design rationale is in `docs/SCOPE.md`.
> The short report is `docs/REPORT.md`.
> The defense walkthrough is `docs/DEMO.md`.
> The UML source is `docs/class-diagram.puml`.

## Requirements

- JDK 17 or newer (`javac` and `java` on the PATH). Tested on JDK 27.
- No Maven/Gradle, no external libraries, no network.

## Build and run

From PowerShell in the project root:

```powershell
.\scripts\build.ps1
.\scripts\run.ps1
```

Or manually:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp out com.compass.App
```

## Tests

```powershell
.\scripts\test.ps1
```

Uses the vendored JUnit 5 console launcher in `lib/` (no Maven, no network).
89 tests cover scoring, mastery bounds, decay, unlock boundaries, study
sessions, recommendation ordering and merging, what-if projection, generated
questions and AI fallback.

## Current status

| Phase | Scope | Status |
|-------|-------|--------|
| 0 | Frozen scope | done |
| 1 | Domain model + UML | done |
| 2 | Walking skeleton (runs, prints the knowledge map) | done |
| 3 | Quiz flow, mastery updates, study sessions | done |
| 4 | Recommendation strategies + receipts + what-if | done |
| 5 | AI service, offline fallback, outage demo | done |
| 6 | CLI polish + sample data | done |
| 7 | JUnit tests | done (89 tests) |
| 8 | Report + final UML | done |
| 9 | Rehearse the three scenarios | next |

## Layout

```
src/main/java/com/compass/
  App.java                 entry point
  cli/ConsoleApp.java      menu + rendering + quiz/session flow
  data/                    sample data and the demo world
  domain/                  entities and the concept graph
  domain/quiz/             question hierarchy, quiz, attempt
  learning/                mastery engine, progress service
  recommendation/          strategies, receipts and what-if projection
  ai/                      AI abstraction: simulated, offline, outage toggle
  util/                    small helpers
src/test/java/com/compass/ JUnit 5 tests
lib/                       JUnit console launcher (vendored)
docs/                      scope, report, demo script and PlantUML diagram
scripts/                   build, run and test scripts
```

## Demo data

Two courses (CS201 Databases, CS210 Java), eight concepts with prerequisites,
seven learning resources, two quizzes, one learning goal, and one student whose
mastery is intentionally uneven so the map shows READY, WEAK, NEW, and LOCKED
states on first run.
