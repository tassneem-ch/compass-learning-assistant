package com.compass.ai;

import com.compass.domain.LearningResource;
import com.compass.domain.MasteryRecord;
import com.compass.domain.Student;
import com.compass.domain.quiz.MultipleChoiceQuestion;
import com.compass.domain.quiz.Question;
import com.compass.domain.quiz.TrueFalseQuestion;
import com.compass.util.TextBar;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Curated fallback used when the primary AI is unavailable.
 *
 * <p>It never touches the network and never throws, so the demo can keep going
 * during an outage. The bank is hand-written on purpose: an outage should
 * degrade quality, not stop the lesson.</p>
 */
public final class OfflineAIService implements AIService {

    private static final Map<String, List<Question>> BANK = buildBank();

    @Override
    public List<Question> generateQuestions(LearningResource resource, int count) {
        Objects.requireNonNull(resource, "resource");
        if (count <= 0) {
            return List.of();
        }

        String conceptId = AISupport.knownConceptId(resource, BANK.keySet());
        if (conceptId == null) {
            return List.of();
        }

        List<Question> available = BANK.get(conceptId);
        return List.copyOf(available.subList(0, Math.min(count, available.size())));
    }

    @Override
    public String summarize(LearningResource resource) {
        Objects.requireNonNull(resource, "resource");
        List<String> sentences = AISupport.sentences(resource.text());
        if (sentences.isEmpty()) {
            return "No offline summary is available for \"" + resource.title() + "\".";
        }

        String summary = sentences.get(0);
        if (sentences.size() > 1 && summary.length() < 160) {
            summary += " " + sentences.get(1);
        }
        return summary;
    }

    @Override
    public String coachInsight(Student student) {
        Objects.requireNonNull(student, "student");

        Map.Entry<String, MasteryRecord> weakest = AISupport.weakestPracticed(student);
        if (weakest == null) {
            return "Offline coach: choose one concept, review it for 15 minutes, then take a short quiz.";
        }
        return "Offline coach: review " + AISupport.prettyConcept(weakest.getKey())
                + " (" + TextBar.percent(weakest.getValue().mastery())
                + ") for 15 minutes, then take a short quiz.";
    }

    private static Map<String, List<Question>> buildBank() {
        Map<String, List<Question>> bank = new LinkedHashMap<>();

        bank.put("sql-basics", List.of(
                new MultipleChoiceQuestion(
                        "offline-sql-basics-1",
                        "What does a primary key do?",
                        "sql-basics", 1,
                        List.of("Identifies each row uniquely", "Sorts the table",
                                "Stores the schema", "Links two tables"), 0),
                new TrueFalseQuestion(
                        "offline-sql-basics-2",
                        "A foreign key points at a row in another table.",
                        "sql-basics", 1, true)));

        bank.put("sql-joins", List.of(
                new MultipleChoiceQuestion(
                        "offline-sql-joins-1",
                        "Which join keeps unmatched rows from the left table?",
                        "sql-joins", 2,
                        List.of("INNER JOIN", "LEFT JOIN", "CROSS JOIN", "SELF JOIN"), 1),
                new TrueFalseQuestion(
                        "offline-sql-joins-2",
                        "An inner join returns rows that match on both sides.",
                        "sql-joins", 1, true),
                new TrueFalseQuestion(
                        "offline-sql-joins-3",
                        "A CROSS JOIN removes duplicate rows.",
                        "sql-joins", 2, false)));

        bank.put("subqueries", List.of(
                new TrueFalseQuestion(
                        "offline-subqueries-1",
                        "A subquery can be used inside a WHERE clause.",
                        "subqueries", 1, true),
                new MultipleChoiceQuestion(
                        "offline-subqueries-2",
                        "What is a correlated subquery?",
                        "subqueries", 2,
                        List.of("One that references the outer query", "One that returns no rows",
                                "One that only uses JOINs", "One that runs before the outer query"), 0)));

        bank.put("indexing", List.of(
                new MultipleChoiceQuestion(
                        "offline-indexing-1",
                        "What is the main cost of adding an index?",
                        "indexing", 2,
                        List.of("Slower writes", "Slower reads", "Larger rows", "Fewer columns"), 0),
                new TrueFalseQuestion(
                        "offline-indexing-2",
                        "Indexes can speed up lookups on the indexed columns.",
                        "indexing", 1, true)));

        bank.put("query-optimization", List.of(
                new TrueFalseQuestion(
                        "offline-query-optimization-1",
                        "Reading the query plan is a sensible first step.",
                        "query-optimization", 1, true),
                new MultipleChoiceQuestion(
                        "offline-query-optimization-2",
                        "Which is usually a sign that a query needs tuning?",
                        "query-optimization", 2,
                        List.of("A full table scan", "A primary key", "A foreign key", "A schema"), 0)));

        bank.put("java-collections", List.of(
                new MultipleChoiceQuestion(
                        "offline-java-collections-1",
                        "Which collection rejects duplicate elements?",
                        "java-collections", 1,
                        List.of("ArrayList", "HashSet", "LinkedList", "ArrayDeque"), 1),
                new TrueFalseQuestion(
                        "offline-java-collections-2",
                        "A HashMap preserves insertion order.",
                        "java-collections", 2, false)));

        bank.put("java-generics", List.of(
                new TrueFalseQuestion(
                        "offline-java-generics-1",
                        "Generics are checked by the compiler.",
                        "java-generics", 1, true),
                new MultipleChoiceQuestion(
                        "offline-java-generics-2",
                        "What does a type parameter such as T represent?",
                        "java-generics", 2,
                        List.of("A concrete type chosen at the call site", "A runtime cast",
                                "A primitive only", "A package name"), 0)));

        bank.put("java-streams", List.of(
                new MultipleChoiceQuestion(
                        "offline-java-streams-1",
                        "Which operation is terminal?",
                        "java-streams", 2,
                        List.of("map", "filter", "collect", "peek"), 2),
                new TrueFalseQuestion(
                        "offline-java-streams-2",
                        "Intermediate stream operations are lazy.",
                        "java-streams", 1, true)));

        return Map.copyOf(bank);
    }
}
