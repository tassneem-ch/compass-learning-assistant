package com.compass.cli;

import com.compass.data.DemoWorld;
import com.compass.domain.Concept;
import com.compass.domain.Course;
import com.compass.domain.LearningGoal;
import com.compass.domain.LearningResource;
import com.compass.domain.Student;
import com.compass.domain.quiz.Quiz;
import com.compass.learning.ProgressService;
import com.compass.util.TextBar;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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
    private final Scanner scanner;

    public ConsoleApp(DemoWorld world) {
        this(world, new Scanner(System.in));
    }

    public ConsoleApp(DemoWorld world, Scanner scanner) {
        this.world = Objects.requireNonNull(world, "world");
        this.progress = new ProgressService(world.graph());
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
                case "3" -> notYet(3, "Taking a quiz");
                case "4" -> notYet(3, "Logging a study session");
                case "5" -> notYet(4, "Next-best-step recommendations");
                case "6" -> notYet(5, "The AI coach");
                case "7" -> notYet(5, "Simulating an AI outage");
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
        System.out.println("  3) Take a quiz                 [phase 3]");
        System.out.println("  4) Log a study session         [phase 3]");
        System.out.println("  5) Next best step              [phase 4]");
        System.out.println("  6) Ask the AI coach            [phase 5]");
        System.out.println("  7) Simulate an AI outage       [phase 5]");
        System.out.println("  0) Exit");
        System.out.print("> ");
    }

    private void notYet(int phase, String feature) {
        System.out.println("[phase " + phase + "] " + feature + " is designed but not wired up yet.");
        System.out.println("          The model and the diagram already include it.");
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
