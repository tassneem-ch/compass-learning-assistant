package com.compass.cli;

import com.compass.ai.OfflineAIService;
import com.compass.ai.ResilientAIService;
import com.compass.ai.SimulatedAIService;
import com.compass.ai.ToggleableAIService;
import com.compass.data.DemoWorld;
import com.compass.domain.Concept;
import com.compass.domain.Confidence;
import com.compass.domain.Course;
import com.compass.domain.LearningGoal;
import com.compass.domain.LearningResource;
import com.compass.domain.Student;
import com.compass.domain.StudySession;
import com.compass.domain.quiz.Answer;
import com.compass.domain.quiz.Question;
import com.compass.domain.quiz.Quiz;
import com.compass.domain.quiz.QuizAttempt;
import com.compass.learning.MasteryEngine;
import com.compass.learning.ProgressService;
import com.compass.recommendation.Projection;
import com.compass.recommendation.Reason;
import com.compass.recommendation.Recommendation;
import com.compass.recommendation.RecommendationContext;
import com.compass.recommendation.RecommendationService;
import com.compass.recommendation.WhatIfProjector;
import com.compass.util.TextBar;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.Set;

/**
 * The console front end.
 *
 * <p>Deliberately thin: it formats and delegates. All decisions live in the
 * domain services, which is why the menu can be replaced by a GUI later
 * without touching the model.</p>
 */
public final class ConsoleApp {

    private static final int BAR_WIDTH = 10;
    private static final int LABEL_WIDTH = 32;

    private final DemoWorld world;
    private final ProgressService progress;
    private final MasteryEngine masteryEngine;
    private final WhatIfProjector projector;
    private final ToggleableAIService aiProvider;
    private final ResilientAIService ai;
    private final Scanner scanner;

    public ConsoleApp(DemoWorld world) {
        this(world, new Scanner(System.in));
    }

    public ConsoleApp(DemoWorld world, Scanner scanner) {
        this.world = Objects.requireNonNull(world, "world");
        this.progress = new ProgressService(world.graph());
        this.masteryEngine = new MasteryEngine(progress);
        this.projector = new WhatIfProjector(progress, world.graph());
        this.aiProvider = new ToggleableAIService(new SimulatedAIService(42L));
        this.ai = new ResilientAIService(aiProvider, new OfflineAIService());
        this.scanner = Objects.requireNonNull(scanner, "scanner");
    }

    public void run() {
        printBanner();
        while (true) {
            printMenu();
            if (!scanner.hasNextLine()) {
                System.out.println();
                return;
            }
            String choice = scanner.nextLine().trim();
            System.out.println();
            switch (choice) {
                case "1" -> printKnowledgeMap();
                case "2" -> printCourses();
                case "3" -> takeQuiz();
                case "4" -> logStudySession();
                case "5" -> nextBestStep();
                case "6" -> aiCoachMenu();
                case "7" -> toggleOutage();
                case "0" -> {
                    System.out.println("Keep learning. Goodbye.");
                    return;
                }
                default -> System.out.println("Unknown option: '" + choice + "'. Try 0-7.");
            }
            System.out.println();
        }
    }

    // ------------------------------------------------------------------ menu

    private void printBanner() {
        System.out.println("==============================================");
        System.out.println("  COMPASS - a concept-map study coach");
        System.out.println("==============================================");
        System.out.println("  student : " + world.student().name());
        System.out.println("  goal    : " + world.goal().description());
        System.out.println();
    }

    private void printMenu() {
        System.out.println("----------------------------------------------");
        System.out.println("  1) Knowledge map");
        System.out.println("  2) Courses and resources");
        System.out.println("  3) Take a quiz");
        System.out.println("  4) Log a study session");
        System.out.println("  5) Next best step");
        System.out.println("  6) Ask the AI coach");
        System.out.println("  7) Toggle AI outage           ["
                + (aiProvider.isAvailable() ? "online" : "offline") + "]");
        System.out.println("  0) Exit");
        System.out.print("> ");
    }

    // -------------------------------------------------------------------- AI

    private void aiCoachMenu() {
        while (true) {
            System.out.println("AI COACH");
            System.out.println("------------------------------------------------");
            System.out.println("  1) Summarize a resource");
            System.out.println("  2) Generate practice questions");
            System.out.println("  3) Ask for a coaching tip");
            System.out.println("  0) Back");
            System.out.print("> ");

            if (!scanner.hasNextLine()) {
                return;
            }
            String choice = scanner.nextLine().trim();
            System.out.println();
            switch (choice) {
                case "1" -> aiSummary();
                case "2" -> aiQuestions();
                case "3" -> aiTip();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Unknown option: '" + choice + "'. Try 0-3.");
            }
            System.out.println();
        }
    }

    private void aiSummary() {
        LearningResource resource = chooseResource();
        if (resource == null) {
            return;
        }

        String summary = ai.summarize(resource);
        System.out.println("SUMMARY - " + resource.title());
        System.out.println("------------------------------------------------");
        System.out.println(summary);
        printAiStatus();
    }

    private void aiQuestions() {
        LearningResource resource = chooseResource();
        if (resource == null) {
            return;
        }

        List<Question> questions = ai.generateQuestions(resource, 3);
        if (questions.isEmpty()) {
            System.out.println("The AI could not generate questions for this resource.");
            printAiStatus();
            return;
        }

        Quiz generated = new Quiz("ai-" + resource.id(),
                "AI practice - " + resource.title(), questions);
        runQuiz(generated);
        printAiStatus();
    }

    private void aiTip() {
        String tip = ai.coachInsight(world.student());
        System.out.println("COACHING TIP");
        System.out.println("------------------------------------------------");
        System.out.println(tip);
        printAiStatus();
    }

    private void toggleOutage() {
        boolean available = aiProvider.toggle();
        System.out.println("SIMULATED AI OUTAGE");
        System.out.println("------------------------------------------------");
        if (available) {
            System.out.println("Outage is OFF. The simulated provider is reachable again.");
        } else {
            System.out.println("Outage is ON. The next AI request will fail and fall back");
            System.out.println("to the curated offline bank. The lesson keeps going.");
        }
    }

    private LearningResource chooseResource() {
        List<LearningResource> resources = new ArrayList<>();
        for (Course course : world.courses()) {
            resources.addAll(course.resources());
        }
        if (resources.isEmpty()) {
            System.out.println("No resources available.");
            return null;
        }

        System.out.println("Resources:");
        for (int i = 0; i < resources.size(); i++) {
            LearningResource resource = resources.get(i);
            System.out.printf("  %d) %-42s %2d min%n",
                    i + 1, resource.title(), resource.estimatedMinutes());
        }
        int index = askIndex(resources.size());
        return index < 0 ? null : resources.get(index);
    }

    private void printAiStatus() {
        System.out.println();
        if (ai.isDegraded()) {
            System.out.println("[AI OFFLINE - using offline coach]");
        } else {
            System.out.println("[AI ONLINE - simulated provider]");
        }
    }

    // ------------------------------------------------------------------- map

    private void printKnowledgeMap() {
        Instant now = world.clock().instant();
        Student student = world.student();

        System.out.println("KNOWLEDGE MAP - " + student.name());
        System.out.println("effective mastery after forgetting | unlock at "
                + TextBar.percent(progress.unlockThreshold())
                + " | half-life " + (int) progress.halfLifeDays() + " days");
        System.out.println("READY = known | WEAK = below threshold | NEW = unlocked, not practised | LOCKED = prerequisite missing");
        System.out.println("FRAGILE = answered correctly but rated confidence LOW");
        System.out.println("A concept you already know stays unlocked even if a prerequisite decays.");
        System.out.println();

        for (Course course : world.courses()) {
            System.out.println(course.title());

            Set<String> courseConceptIds = course.conceptIds();
            Map<String, List<Concept>> children = new LinkedHashMap<>();
            List<Concept> roots = new ArrayList<>();

            for (String conceptId : courseConceptIds) {
                Concept concept = world.graph().get(conceptId);
                Concept primaryParent = null;
                for (Concept prerequisite : world.graph().prerequisitesOf(conceptId)) {
                    if (courseConceptIds.contains(prerequisite.id())) {
                        primaryParent = prerequisite;
                        break;
                    }
                }
                if (primaryParent == null) {
                    roots.add(concept);
                } else {
                    // A concept can have several prerequisites. Draw it once, under
                    // its first prerequisite, so the map stays a readable tree while
                    // the model remains a DAG. Other prerequisites still appear in
                    // the LOCKED reason.
                    children.computeIfAbsent(primaryParent.id(), key -> new ArrayList<>()).add(concept);
                }
            }

            for (int i = 0; i < roots.size(); i++) {
                renderNode(roots.get(i), "", i == roots.size() - 1, true, children, now);
            }

            double courseProgress = progress.courseProgress(student, course, now);
            System.out.println("  course progress: " + TextBar.percent(courseProgress)
                    + "  [" + TextBar.of(courseProgress, BAR_WIDTH) + "]");
            System.out.println();
        }

        LearningGoal goal = world.goal();
        double goalProgress = progress.goalProgress(student, goal, now);
        System.out.println("GOAL: " + goal.description());
        System.out.println("  " + TextBar.percent(goalProgress) + " of the way to "
                + TextBar.percent(goal.targetMastery()) + " by " + goal.deadline()
                + "  [" + TextBar.of(goalProgress, BAR_WIDTH) + "]");
    }

    private void renderNode(Concept concept, String indent, boolean last, boolean root,
                            Map<String, List<Concept>> children, Instant now) {
        String connector = root ? "" : (last ? "\\-- " : "+-- ");
        String label = indent + connector + concept.name();
        System.out.println(String.format("%-" + LABEL_WIDTH + "s", label) + stats(concept, now));

        List<Concept> kids = children.getOrDefault(concept.id(), List.of());
        String childIndent = root ? "    " : indent + (last ? "    " : "|   ");
        for (int i = 0; i < kids.size(); i++) {
            renderNode(kids.get(i), childIndent, i == kids.size() - 1, false, children, now);
        }
    }

    private String stats(Concept concept, Instant now) {
        Student student = world.student();
        double effective = progress.effectiveMastery(student, concept.id(), now);
        double raw = student.profile().record(concept.id()).mastery();
        boolean practiced = student.profile().record(concept.id()).isPracticed();
        boolean unlocked = progress.isUnlocked(student, concept.id(), now);

        String status;
        if (!unlocked) {
            status = "LOCKED (needs " + missingPrerequisites(concept, now) + ")";
        } else if (!practiced) {
            status = "NEW";
        } else if (effective < progress.unlockThreshold()) {
            status = "WEAK";
        } else {
            status = "READY";
        }

        boolean due = practiced && progress.isDueForReview(student, concept.id(), now);
        if (due) {
            status += " / review due (was " + TextBar.percent(raw) + ")";
        }
        if (practiced && student.profile().record(concept.id()).isFragile()) {
            status += " / FRAGILE";
        }

        return "[" + TextBar.of(effective, BAR_WIDTH) + "] "
                + String.format("%3s", TextBar.percent(effective)) + "  " + status;
    }

    private String missingPrerequisites(Concept concept, Instant now) {
        List<String> missing = new ArrayList<>();
        for (Concept prerequisite : world.graph().prerequisitesOf(concept.id())) {
            if (progress.effectiveMastery(world.student(), prerequisite.id(), now)
                    < progress.unlockThreshold()) {
                missing.add(prerequisite.name());
            }
        }
        if (missing.isEmpty()) {
            return "prerequisite data";
        }
        return String.join(", ", missing) + " >= " + TextBar.percent(progress.unlockThreshold());
    }

    // --------------------------------------------------------- next best step

    private void nextBestStep() {
        Instant now = world.clock().instant();
        RecommendationContext context = new RecommendationContext(
                world.student(), world.graph(), world.goal(), now);

        List<Recommendation> recommendations =
                RecommendationService.withDefaults().nextSteps(context, 3);

        System.out.println("NEXT BEST STEP");
        System.out.println("------------------------------------------------");
        if (recommendations.isEmpty()) {
            System.out.println("Nothing urgent. Pick any unlocked concept and start a session.");
            return;
        }

        int rank = 1;
        for (Recommendation recommendation : recommendations) {
            System.out.println(rank + ") " + recommendation.action()
                    + " \"" + recommendation.conceptName() + "\""
                    + "  (~" + recommendation.estimatedMinutes() + " min)");
            System.out.println("   why:");
            for (Reason reason : recommendation.reasons()) {
                System.out.println("     - " + reason.text());
            }

            Projection projection = projector.projectCorrectAnswer(
                    world.student(), recommendation.conceptId(), 2, now);
            String unlockNote = projection.unlockedConcepts().isEmpty()
                    ? ""
                    : ", unlocks " + String.join(", ", projection.unlockedConcepts());
            System.out.printf("   if you answer one medium question correctly:%n"
                            + "     %s -> %s (%+d)%s%n",
                    TextBar.percent(projection.before()),
                    TextBar.percent(projection.after()),
                    (long) Math.round(projection.delta() * 100),
                    unlockNote);
            System.out.println();
            rank++;
        }

        System.out.println("Projection uses one correct medium-difficulty question.");
        System.out.println("Press 1 to see the map, 3 to take a quiz, 4 to log a session.");
    }

    // ------------------------------------------------------------- practice

    private void takeQuiz() {
        List<Quiz> quizzes = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (Course course : world.courses()) {
            for (Quiz quiz : course.quizzes()) {
                quizzes.add(quiz);
                labels.add(course.title() + " - " + quiz.title());
            }
        }
        if (quizzes.isEmpty()) {
            System.out.println("No quizzes available.");
            return;
        }

        System.out.println("Available quizzes:");
        for (int i = 0; i < quizzes.size(); i++) {
            System.out.printf("  %d) %-52s %d questions%n",
                    i + 1, labels.get(i), quizzes.get(i).questionCount());
        }
        int index = askIndex(quizzes.size());
        if (index < 0) {
            return;
        }
        runQuiz(quizzes.get(index));
    }

    private void runQuiz(Quiz quiz) {
        System.out.println();
        System.out.println(quiz.title());
        System.out.println("------------------------------------------------");

        Map<String, String> answers = new LinkedHashMap<>();
        int number = 1;
        for (Question question : quiz.questions()) {
            System.out.print(question.render(number++));
            answers.put(question.id(), ask("  your answer> "));
        }
        Confidence confidence = askConfidence();

        Instant now = world.clock().instant();
        Student student = world.student();

        Map<String, Double> beforeMastery = new LinkedHashMap<>();
        for (Question question : quiz.questions()) {
            beforeMastery.putIfAbsent(question.conceptId(),
                    progress.effectiveMastery(student, question.conceptId(), now));
        }
        Set<String> lockedBefore = lockedConcepts(now);

        QuizAttempt attempt = quiz.grade(answers, confidence, now);
        masteryEngine.apply(student, attempt, now);

        System.out.println();
        System.out.println("RESULT: " + attempt.score() + "/" + attempt.maxScore()
                + "  (" + TextBar.percent(attempt.accuracy()) + ")"
                + "   confidence: " + confidence);
        int questionNumber = 1;
        Map<String, String> givenByQuestion = new LinkedHashMap<>();
        for (Answer answer : attempt.answers()) {
            givenByQuestion.put(answer.questionId(), answer.given());
        }
        for (Question question : quiz.questions()) {
            boolean correct = attempt.isCorrect(question.id());
            String given = givenByQuestion.getOrDefault(question.id(), "");
            System.out.println("  " + (correct ? "[ok]   " : "[wrong]")
                    + " Q" + questionNumber
                    + "  you: " + (given.isEmpty() ? "-" : given)
                    + "   correct: " + question.correctAnswer());
            questionNumber++;
        }

        System.out.println();
        System.out.println("Mastery changes:");
        for (Map.Entry<String, Double> entry : beforeMastery.entrySet()) {
            String conceptId = entry.getKey();
            double after = progress.effectiveMastery(student, conceptId, now);
            System.out.printf("  %-22s %s -> %s%n",
                    world.graph().get(conceptId).name(),
                    TextBar.percent(entry.getValue()),
                    TextBar.percent(after));
        }

        List<String> unlocked = newlyUnlocked(lockedBefore, now);
        if (!unlocked.isEmpty()) {
            System.out.println("Unlocked: " + String.join(", ", unlocked));
        }

        for (Map.Entry<String, Double> entry : beforeMastery.entrySet()) {
            if (student.profile().record(entry.getKey()).isFragile()) {
                System.out.println("FRAGILE: " + world.graph().get(entry.getKey()).name()
                        + " - right answer, low confidence. Review it soon.");
            }
        }

        System.out.println();
        System.out.println("Press 1 to see the updated knowledge map.");
    }

    private void logStudySession() {
        List<Concept> concepts = new ArrayList<>(world.graph().all());
        System.out.println("Which concept did you study?");
        for (int i = 0; i < concepts.size(); i++) {
            System.out.printf("  %d) %s%n", i + 1, concepts.get(i).name());
        }
        int index = askIndex(concepts.size());
        if (index < 0) {
            return;
        }
        Concept concept = concepts.get(index);
        int minutes = askMinutes();

        Instant now = world.clock().instant();
        double before = progress.effectiveMastery(world.student(), concept.id(), now);

        StudySession session = new StudySession(now, minutes, Set.of(concept.id()));
        masteryEngine.applyStudySession(world.student(), session);

        double after = progress.effectiveMastery(world.student(), concept.id(), now);

        System.out.println();
        System.out.println("Logged " + minutes + " min on " + concept.name() + ".");
        System.out.printf("  mastery: %s -> %s%n",
                TextBar.percent(before), TextBar.percent(after));
        System.out.println("  A session refreshes the decay clock and adds a small gain.");
        System.out.println("  Quizzes move mastery much more.");
    }

    private Set<String> lockedConcepts(Instant now) {
        Set<String> locked = new LinkedHashSet<>();
        for (Concept concept : world.graph().all()) {
            if (!progress.isUnlocked(world.student(), concept.id(), now)) {
                locked.add(concept.id());
            }
        }
        return locked;
    }

    private List<String> newlyUnlocked(Set<String> lockedBefore, Instant now) {
        List<String> names = new ArrayList<>();
        for (String conceptId : lockedBefore) {
            if (progress.isUnlocked(world.student(), conceptId, now)) {
                names.add(world.graph().get(conceptId).name());
            }
        }
        return names;
    }

    private Confidence askConfidence() {
        String raw = ask("  confidence (LOW / MEDIUM / HIGH) [MEDIUM]> ").toUpperCase(Locale.ROOT);
        return switch (raw) {
            case "L", "LOW" -> Confidence.LOW;
            case "H", "HIGH" -> Confidence.HIGH;
            default -> Confidence.MEDIUM;
        };
    }

    private int askMinutes() {
        String raw = ask("  minutes [25]> ");
        if (raw.isEmpty()) {
            return 25;
        }
        try {
            int minutes = Integer.parseInt(raw);
            if (minutes < 1 || minutes > 240) {
                System.out.println("  allowed range is 1-240, using 25.");
                return 25;
            }
            return minutes;
        } catch (NumberFormatException notANumber) {
            System.out.println("  not a number, using 25.");
            return 25;
        }
    }

    private int askIndex(int size) {
        String raw = ask("  choose 1-" + size + " (blank to cancel)> ");
        if (raw.isEmpty()) {
            return -1;
        }
        try {
            int choice = Integer.parseInt(raw);
            if (choice < 1 || choice > size) {
                System.out.println("  out of range.");
                return -1;
            }
            return choice - 1;
        } catch (NumberFormatException notANumber) {
            System.out.println("  not a number.");
            return -1;
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    // --------------------------------------------------------------- courses

    private void printCourses() {
        for (Course course : world.courses()) {
            System.out.println(course.title() + "  [" + course.id() + "]");

            List<String> conceptNames = new ArrayList<>();
            for (String conceptId : course.conceptIds()) {
                conceptNames.add(world.graph().get(conceptId).name());
            }
            System.out.println("  concepts : " + String.join(", ", conceptNames));

            System.out.println("  resources:");
            for (LearningResource resource : course.resources()) {
                System.out.printf("    - %-42s %-13s %2d min%n",
                        resource.title(), resource.type(), resource.estimatedMinutes());
            }

            System.out.println("  quizzes:");
            for (Quiz quiz : course.quizzes()) {
                System.out.printf("    - %-42s %d questions, max score %d%n",
                        quiz.title(), quiz.questionCount(), quiz.maxScore());
            }
            System.out.println();
        }
    }
}
