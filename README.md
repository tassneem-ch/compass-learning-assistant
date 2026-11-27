# Compass - a concept-map study coach

Compass is a console Java application for the OOP course project
(*AI-Powered Personal Learning Assistant*). It models learning as a graph of
concepts whose mastery grows with practice and decays with time, then
recommends the single best next study step and explains why.

> The full design rationale is in `docs/SCOPE.md`.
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

## Current status

| Phase | Scope | Status |
|-------|-------|--------|
| 0 | Frozen scope | done |
| 1 | Domain model + UML | done |
| 2 | Walking skeleton (runs, prints the knowledge map) | done |
| 3 | Quiz flow, mastery updates, study sessions | next |
| 4 | Recommendation strategies + receipts + what-if | planned |
| 5 | AI service, offline fallback, outage demo | planned |
| 6 | CLI polish + sample data | planned |
| 7 | JUnit tests | planned |
| 8 | Report + final UML | planned |

## Layout

```
src/main/java/com/compass/
  App.java                 entry point
  cli/ConsoleApp.java      menu + rendering
  data/                    sample data and the demo world
  domain/                  entities and the concept graph
  domain/quiz/             question hierarchy, quiz, attempt
  learning/                mastery engine, progress service
  recommendation/          strategy interface + implementations
  ai/                      AI abstraction, simulated + offline + resilient
  util/                    small helpers
docs/                      scope document and PlantUML diagram
scripts/                   build and run scripts
```

## Demo data

Two courses (CS201 Databases, CS210 Java), eight concepts with prerequisites,
six learning resources, two quizzes, one learning goal, and one student whose
mastery is intentionally uneven so the map shows READY, WEAK, NEW, and LOCKED
states on first run.
