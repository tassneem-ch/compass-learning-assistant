package com.compass.ai;

import com.compass.domain.Confidence;
import com.compass.domain.LearningResource;
import com.compass.domain.ResourceType;
import com.compass.domain.Student;
import com.compass.domain.quiz.Question;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OfflineAIServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-27T09:00:00Z");

    private final OfflineAIService ai = new OfflineAIService();
    private final LearningResource resource = new LearningResource(
            "r-joins", "Joins primer", ResourceType.ARTICLE, 10,
            "A left join keeps every row from the left table. "
                    + "An inner join returns only matching rows.",
            Set.of("sql-joins"));

    @Test
    void returnsBankQuestionsForAKnownConcept() {
        List<Question> questions = ai.generateQuestions(resource, 2);

        assertEquals(2, questions.size());
        for (Question question : questions) {
            assertEquals("sql-joins", question.conceptId());
            assertTrue(question.isCorrect(question.correctAnswer()));
        }
    }

    @Test
    void respectsTheRequestedCount() {
        assertEquals(1, ai.generateQuestions(resource, 1).size());
    }

    @Test
    void aNonPositiveCountReturnsNoQuestions() {
        assertTrue(ai.generateQuestions(resource, 0).isEmpty());
        assertTrue(ai.generateQuestions(resource, -1).isEmpty());
    }

    @Test
    void anUnknownConceptReturnsNoQuestions() {
        LearningResource unknown = new LearningResource(
                "r-unknown", "Unknown", ResourceType.ARTICLE, 5, "Some text.", Set.of("unknown"));

        assertTrue(ai.generateQuestions(unknown, 2).isEmpty());
    }

    @Test
    void summaryUsesTheResourceText() {
        String summary = ai.summarize(resource);

        assertFalse(summary.isBlank());
        assertTrue(summary.contains("left join"));
    }

    @Test
    void summaryOfEmptyTextIsStillHelpful() {
        LearningResource empty = new LearningResource(
                "r-empty", "Empty", ResourceType.ARTICLE, 5, "", Set.of());

        String summary = ai.summarize(empty);

        assertFalse(summary.isBlank());
        assertTrue(summary.contains("Empty"));
    }

    @Test
    void coachInsightPersonalisesTheWeakestConcept() {
        Student student = new Student("s", "Sam");
        student.profile().record("sql-basics").recordPractice(0.4, Confidence.HIGH, NOW);
        student.profile().record("sql-joins").recordPractice(0.7, Confidence.HIGH, NOW);

        String insight = ai.coachInsight(student);

        assertTrue(insight.contains("Sql Basics"));
        assertTrue(insight.contains("40%"));
    }

    @Test
    void coachInsightWorksWithoutHistory() {
        String insight = ai.coachInsight(new Student("s", "Sam"));

        assertFalse(insight.isBlank());
        assertTrue(insight.toLowerCase().contains("offline"));
    }
}
