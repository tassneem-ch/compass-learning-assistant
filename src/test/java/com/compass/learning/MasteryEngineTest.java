package com.compass.learning;

import com.compass.domain.Concept;
import com.compass.domain.ConceptGraph;
import com.compass.domain.Confidence;
import com.compass.domain.MasteryRecord;
import com.compass.domain.Student;
import com.compass.domain.StudySession;
import com.compass.domain.quiz.MultipleChoiceQuestion;
import com.compass.domain.quiz.Quiz;
import com.compass.domain.quiz.QuizAttempt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MasteryEngineTest {

    private static final Instant NOW = Instant.parse("2026-11-27T09:00:00Z");

    private ProgressService progress;
    private MasteryEngine engine;
    private Student student;

    @BeforeEach
    void setUp() {
        ConceptGraph graph = new ConceptGraph().add(new Concept("c1", "Concept One"));
        progress = new ProgressService(graph);
        engine = new MasteryEngine(progress);
        student = new Student("s", "Sam");
    }

    /** One question on c1 whose correct answer is B, answered correctly or not. */
    private QuizAttempt attempt(boolean correct, int difficulty, Confidence confidence) {
        Quiz quiz = new Quiz("q", "Quiz", List.of(
                new MultipleChoiceQuestion("q1", "Pick B", "c1", difficulty,
                        List.of("A", "B"), 1)));
        return quiz.grade(Map.of("q1", correct ? "B" : "A"), confidence, NOW);
    }

    @Test
    void correctAnswerUsesTheGainFormula() {
        student.profile().record("c1").recordPractice(0.5, Confidence.MEDIUM, NOW);

        engine.apply(student, attempt(true, 2, Confidence.HIGH), NOW);

        // 0.5 + 0.30 * 2 * (1 - 0.5) = 0.8
        assertEquals(0.8, student.profile().record("c1").mastery(), 1e-9);
    }

    @Test
    void wrongAnswerUsesTheLossFormula() {
        student.profile().record("c1").recordPractice(0.8, Confidence.MEDIUM, NOW);

        engine.apply(student, attempt(false, 1, Confidence.MEDIUM), NOW);

        // 0.8 - 0.35 * 1 * 0.8 = 0.52
        assertEquals(0.52, student.profile().record("c1").mastery(), 1e-9);
    }

    @Test
    void repeatedCorrectAnswersStayWithinBounds() {
        for (int i = 0; i < 20; i++) {
            engine.apply(student, attempt(true, 3, Confidence.HIGH), NOW);
        }
        assertEquals(1.0, student.profile().record("c1").mastery(), 1e-9);
    }

    @Test
    void repeatedWrongAnswersStayWithinBounds() {
        student.profile().record("c1").recordPractice(0.5, Confidence.MEDIUM, NOW);

        for (int i = 0; i < 20; i++) {
            engine.apply(student, attempt(false, 3, Confidence.LOW), NOW);
        }
        assertEquals(0.0, student.profile().record("c1").mastery(), 1e-9);
    }

    @Test
    void startsFromEffectiveMasteryNotTheStoredPeak() {
        student.profile().record("c1")
                .recordPractice(1.0, Confidence.HIGH, NOW.minus(21, ChronoUnit.DAYS));

        engine.apply(student, attempt(true, 1, Confidence.HIGH), NOW);

        // effective was 0.5, then 0.5 + 0.30 * 1 * 0.5 = 0.65
        assertEquals(0.65, student.profile().record("c1").mastery(), 1e-9);
    }

    @Test
    void questionsOnTheSameConceptApplyInOrder() {
        Quiz quiz = new Quiz("q", "Quiz", List.of(
                new MultipleChoiceQuestion("q1", "p", "c1", 2, List.of("A", "B"), 1),
                new MultipleChoiceQuestion("q2", "p", "c1", 2, List.of("A", "B"), 1)));
        QuizAttempt attempt = quiz.grade(Map.of("q1", "B", "q2", "B"), Confidence.HIGH, NOW);
        student.profile().record("c1").recordPractice(0.5, Confidence.MEDIUM, NOW);

        engine.apply(student, attempt, NOW);

        // 0.5 -> 0.8 -> 0.92
        assertEquals(0.92, student.profile().record("c1").mastery(), 1e-9);
    }

    @Test
    void correctButUnsureIsFragile() {
        engine.apply(student, attempt(true, 1, Confidence.LOW), NOW);

        assertTrue(student.profile().record("c1").isFragile());
    }

    @Test
    void confidentCorrectAnswerIsNotFragile() {
        engine.apply(student, attempt(true, 1, Confidence.HIGH), NOW);

        assertFalse(student.profile().record("c1").isFragile());
    }

    @Test
    void wrongAnswerIsNotFragileEvenWhenUnsure() {
        engine.apply(student, attempt(false, 1, Confidence.LOW), NOW);

        assertFalse(student.profile().record("c1").isFragile());
    }

    @Test
    void studySessionAddsCappedGainAndRefreshesPractice() {
        student.profile().record("c1").recordPractice(0.4, Confidence.MEDIUM, NOW);

        engine.applyStudySession(student, new StudySession(NOW, 30, Set.of("c1")));

        MasteryRecord record = student.profile().record("c1");
        assertEquals(0.5, record.mastery(), 1e-9);
        assertEquals(NOW, record.lastPracticed());
        assertEquals(2, record.attempts());
    }

    @Test
    void shortStudySessionAddsProportionalGain() {
        student.profile().record("c1").recordPractice(0.4, Confidence.MEDIUM, NOW);

        engine.applyStudySession(student, new StudySession(NOW, 15, Set.of("c1")));

        assertEquals(0.45, student.profile().record("c1").mastery(), 1e-9);
    }

    @Test
    void studySessionNeverExceedsOne() {
        student.profile().record("c1").recordPractice(0.98, Confidence.MEDIUM, NOW);

        engine.applyStudySession(student, new StudySession(NOW, 60, Set.of("c1")));

        assertEquals(1.0, student.profile().record("c1").mastery(), 1e-9);
    }
}
