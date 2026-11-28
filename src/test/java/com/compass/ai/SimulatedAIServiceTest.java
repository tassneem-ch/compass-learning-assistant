package com.compass.ai;

import com.compass.domain.Confidence;
import com.compass.domain.LearningResource;
import com.compass.domain.ResourceType;
import com.compass.domain.Student;
import com.compass.domain.quiz.MultipleChoiceQuestion;
import com.compass.domain.quiz.Question;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulatedAIServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-27T09:00:00Z");

    private static final String TEXT =
            "An inner join returns only rows that match the join condition on both sides. "
                    + "A left join keeps every row from the left table and fills the right side "
                    + "with nulls when there is no match. A cross join pairs every row with every row.";

    private final LearningResource resource = new LearningResource(
            "r-joins", "Joins primer", ResourceType.ARTICLE, 10, TEXT, Set.of("sql-joins"));

    @Test
    void theSameSeedAndResourceProduceTheSameQuestions() {
        SimulatedAIService ai = new SimulatedAIService(7);

        List<Question> first = ai.generateQuestions(resource, 4);
        List<Question> second = ai.generateQuestions(resource, 4);

        assertEquals(first.size(), second.size());
        for (int i = 0; i < first.size(); i++) {
            assertEquals(first.get(i).id(), second.get(i).id());
            assertEquals(first.get(i).prompt(), second.get(i).prompt());
            assertEquals(first.get(i).correctAnswer(), second.get(i).correctAnswer());
        }
    }

    @Test
    void generatesTheRequestedNumberOfQuestions() {
        assertEquals(3, new SimulatedAIService(1).generateQuestions(resource, 3).size());
    }

    @Test
    void aNonPositiveCountReturnsNoQuestions() {
        SimulatedAIService ai = new SimulatedAIService(1);

        assertTrue(ai.generateQuestions(resource, 0).isEmpty());
        assertTrue(ai.generateQuestions(resource, -2).isEmpty());
    }

    @Test
    void generatedQuestionsAreWellFormedAndGradeable() {
        List<Question> questions = new SimulatedAIService(3).generateQuestions(resource, 4);

        assertFalse(questions.isEmpty());
        for (Question question : questions) {
            assertFalse(question.id().isBlank());
            assertFalse(question.prompt().isBlank());
            assertEquals("sql-joins", question.conceptId());
            assertTrue(question.difficulty() >= 1 && question.difficulty() <= 3);
            assertTrue(question.isCorrect(question.correctAnswer()));
            if (question instanceof MultipleChoiceQuestion multipleChoice) {
                assertTrue(multipleChoice.options().size() >= 2);
            }
        }
    }

    @Test
    void emptyTextProducesNoQuestions() {
        LearningResource empty = new LearningResource(
                "r-empty", "Empty", ResourceType.ARTICLE, 5, "", Set.of("sql-joins"));

        assertTrue(new SimulatedAIService(1).generateQuestions(empty, 3).isEmpty());
    }

    @Test
    void summaryIsShortAndNonEmpty() {
        String summary = new SimulatedAIService(1).summarize(resource);

        assertFalse(summary.isBlank());
        assertTrue(summary.length() <= 283, "summary should stay short: " + summary.length());
    }

    @Test
    void summaryOfEmptyTextStillMentionsTheResource() {
        LearningResource empty = new LearningResource(
                "r-empty", "Empty", ResourceType.ARTICLE, 5, "", Set.of());

        String summary = new SimulatedAIService(1).summarize(empty);

        assertFalse(summary.isBlank());
        assertTrue(summary.contains("Empty"));
    }

    @Test
    void coachInsightIsHelpfulWithoutHistory() {
        String insight = new SimulatedAIService(1).coachInsight(new Student("s", "Sam"));

        assertFalse(insight.isBlank());
        assertTrue(insight.toLowerCase().contains("practice"));
    }

    @Test
    void coachInsightFlagsFragileKnowledgeFirst() {
        Student student = new Student("s", "Sam");
        student.profile().record("sql-joins").recordPractice(0.8, Confidence.LOW, NOW, true);
        student.profile().record("sql-basics").recordPractice(0.2, Confidence.HIGH, NOW);

        String insight = new SimulatedAIService(1).coachInsight(student);

        assertTrue(insight.contains("Sql Joins"));
        assertTrue(insight.toLowerCase().contains("fragile"));
    }

    @Test
    void coachInsightFallsBackToTheWeakestPractisedConcept() {
        Student student = new Student("s", "Sam");
        student.profile().record("sql-basics").recordPractice(0.4, Confidence.HIGH, NOW);
        student.profile().record("sql-joins").recordPractice(0.7, Confidence.HIGH, NOW);

        String insight = new SimulatedAIService(1).coachInsight(student);

        assertTrue(insight.contains("Sql Basics"));
        assertTrue(insight.contains("40%"));
    }
}
