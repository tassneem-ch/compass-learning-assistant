package com.compass.data;

import com.compass.domain.Concept;
import com.compass.domain.ConceptGraph;
import com.compass.domain.Confidence;
import com.compass.domain.Course;
import com.compass.domain.LearningGoal;
import com.compass.domain.LearningResource;
import com.compass.domain.ResourceType;
import com.compass.domain.Student;
import com.compass.domain.quiz.MultipleChoiceQuestion;
import com.compass.domain.quiz.Quiz;
import com.compass.domain.quiz.TrueFalseQuestion;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

/**
 * The seeded demo world.
 *
 * <p>Mastery is deliberately uneven so the first run shows every map state:
 * READY, WEAK, NEW and LOCKED. Dates are relative to "now" so the demo always
 * looks fresh.</p>
 */
public final class SampleData {

    private SampleData() {
    }

    public static DemoWorld buildDemoWorld() {
        Clock clock = Clock.systemDefaultZone();
        Instant now = clock.instant();

        // --- Concepts (prerequisites first) ---------------------------------
        Concept sqlBasics = new Concept("sql-basics", "SQL Basics");
        Concept sqlJoins = new Concept("sql-joins", "SQL Joins").requires(sqlBasics);
        Concept subqueries = new Concept("subqueries", "Subqueries").requires(sqlJoins);
        Concept indexing = new Concept("indexing", "Indexing").requires(sqlBasics);
        Concept queryOptimization = new Concept("query-optimization", "Query Optimization")
                .requires(indexing, sqlJoins);

        Concept javaCollections = new Concept("java-collections", "Java Collections");
        Concept javaGenerics = new Concept("java-generics", "Generics").requires(javaCollections);
        Concept javaStreams = new Concept("java-streams", "Streams API").requires(javaGenerics);

        ConceptGraph graph = new ConceptGraph()
                .add(sqlBasics)
                .add(sqlJoins)
                .add(subqueries)
                .add(indexing)
                .add(queryOptimization)
                .add(javaCollections)
                .add(javaGenerics)
                .add(javaStreams);

        // --- Student with an uneven history ---------------------------------
        Student student = new Student("s-001", "Amina");
        student.profile().record("sql-basics")
                .recordPractice(0.82, Confidence.HIGH, now.minus(2, ChronoUnit.DAYS));
        student.profile().record("sql-joins")
                .recordPractice(0.63, Confidence.LOW, now.minus(6, ChronoUnit.DAYS));
        student.profile().record("indexing")
                .recordPractice(0.34, Confidence.LOW, now.minus(12, ChronoUnit.DAYS));
        student.profile().record("java-collections")
                .recordPractice(0.55, Confidence.MEDIUM, now.minus(9, ChronoUnit.DAYS));
        student.profile().record("java-generics")
                .recordPractice(0.71, Confidence.HIGH, now.minus(1, ChronoUnit.DAYS));

        // --- CS201 Databases ------------------------------------------------
        Course databases = new Course("cs201", "CS201 Databases")
                .addConcept(sqlBasics)
                .addConcept(sqlJoins)
                .addConcept(subqueries)
                .addConcept(indexing)
                .addConcept(queryOptimization)
                .addResource(new LearningResource(
                        "r-sql-1", "Relational model in 10 minutes", ResourceType.VIDEO, 10,
                        "A relational database stores data in tables made of rows and columns. "
                                + "Each table has a schema that names its columns and their types. "
                                + "A primary key uniquely identifies a row, and a foreign key points "
                                + "at a row in another table.",
                        Set.of("sql-basics")))
                .addResource(new LearningResource(
                        "r-sql-2", "Joins, explained with Venn diagrams", ResourceType.ARTICLE, 15,
                        "An inner join returns only rows that match the join condition on both sides. "
                                + "A left join keeps every row from the left table and fills the right "
                                + "side with nulls when there is no match. A cross join pairs every row "
                                + "with every row and is rarely what you want by accident.",
                        Set.of("sql-joins")))
                .addResource(new LearningResource(
                        "r-sql-3", "Indexing trade-offs", ResourceType.ARTICLE, 20,
                        "An index is a separate structure that speeds up lookups on one or more "
                                + "columns. Indexes make reads faster but writes slower, because every "
                                + "insert must also update the index. Choose indexes for the columns you "
                                + "filter and join on most often.",
                        Set.of("indexing")))
                .addResource(new LearningResource(
                        "r-sql-4", "Query optimization walkthrough", ResourceType.EXERCISE, 25,
                        "Start by reading the query plan. Look for full table scans, missing indexes, "
                                + "and joins that filter too late. Move selective filters earlier and "
                                + "avoid selecting columns you never use.",
                        Set.of("query-optimization", "sql-joins", "indexing")))
                .addQuiz(new Quiz("q-joins", "SQL Joins check-up", List.of(
                        new MultipleChoiceQuestion(
                                "q-joins-1",
                                "Which join keeps unmatched rows from the left table?",
                                "sql-joins", 2,
                                List.of("INNER JOIN", "LEFT JOIN", "CROSS JOIN", "SELF JOIN"), 1),
                        new TrueFalseQuestion(
                                "q-joins-2",
                                "A CROSS JOIN returns the Cartesian product of both tables.",
                                "sql-joins", 2, true),
                        new MultipleChoiceQuestion(
                                "q-joins-3",
                                "What does the ON clause specify in a JOIN?",
                                "sql-joins", 1,
                                List.of("The join condition", "The sort order",
                                        "The table alias", "The index"), 0))));

        // --- CS210 Java -----------------------------------------------------
        Course javaCourse = new Course("cs210", "CS210 Java")
                .addConcept(javaCollections)
                .addConcept(javaGenerics)
                .addConcept(javaStreams)
                .addResource(new LearningResource(
                        "r-java-1", "Collections cheat sheet", ResourceType.DOCUMENTATION, 12,
                        "ArrayList is a resizable array with fast random access. HashMap gives "
                                + "average constant-time lookup by key. Choose a collection by the "
                                + "operations you need most, not by habit.",
                        Set.of("java-collections")))
                .addResource(new LearningResource(
                        "r-java-2", "Generics without the headache", ResourceType.VIDEO, 18,
                        "Generics let the compiler check types instead of you casting at runtime. "
                                + "A type parameter such as T is replaced by a concrete type at the call "
                                + "site. Wildcards express variance when a method only reads or only writes.",
                        Set.of("java-generics")))
                .addResource(new LearningResource(
                        "r-java-3", "Streams in practice", ResourceType.EXERCISE, 20,
                        "A stream pipeline is a source, zero or more intermediate operations, and one "
                                + "terminal operation. Intermediate operations such as map and filter are "
                                + "lazy. Nothing runs until the terminal operation asks for a result.",
                        Set.of("java-streams", "java-generics")))
                .addQuiz(new Quiz("q-collections", "Java Collections check-up", List.of(
                        new MultipleChoiceQuestion(
                                "q-collections-1",
                                "Which collection guarantees unique elements?",
                                "java-collections", 1,
                                List.of("ArrayList", "HashSet", "LinkedList", "ArrayDeque"), 1),
                        new TrueFalseQuestion(
                                "q-collections-2",
                                "A HashMap preserves insertion order.",
                                "java-collections", 2, false))));

        LearningGoal goal = new LearningGoal(
                "g-1",
                "Be ready for the databases exam",
                Set.of("sql-joins", "subqueries", "query-optimization"),
                0.70,
                LocalDate.now(clock).plusDays(10));

        return new DemoWorld(student, List.of(databases, javaCourse), graph, goal, clock);
    }
}
