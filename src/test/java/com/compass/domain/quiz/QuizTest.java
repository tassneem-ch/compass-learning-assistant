package com.compass.domain.quiz;

import com.compass.domain.Confidence;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizTest {

    private static final Instant NOW = Instant.parse("2026-11-27T09:00:00Z");

    private Quiz quiz() {
        return new Quiz("q", "Sample", List.of(
                new MultipleChoiceQuestion("q1", "Pick B", "c1", 2,
                        List.of("A", "B", "C"), 1),
                new TrueFalseQuestion("q2", "True?", "c1", 1, true)));
    }

    @Test
    void multipleChoiceAcceptsLetterNumberAndCase() {
        Question question = new MultipleChoiceQuestion("q1", "Pick B", "c1", 2,
                List.of("A", "B", "C"), 1);

        assertTrue(question.isCorrect("B"));
        assertTrue(question.isCorrect("b"));
        assertTrue(question.isCorrect("2"));
        assertTrue(question.isCorrect(" 2 "));
        assertFalse(question.isCorrect("A"));
        assertFalse(question.isCorrect("4"));
        assertFalse(question.isCorrect("Z"));
        assertFalse(question.isCorrect(""));
        assertFalse(question.isCorrect(null));
    }

    @Test
    void trueFalseAcceptsWordsAndLetters() {
        Question question = new TrueFalseQuestion("q2", "True?", "c1", 1, true);

        assertTrue(question.isCorrect("T"));
        assertTrue(question.isCorrect("true"));
        assertFalse(question.isCorrect("F"));
        assertFalse(question.isCorrect("false"));
        assertFalse(question.isCorrect("maybe"));
        assertFalse(question.isCorrect(null));
    }

    @Test
    void gradesAnAllCorrectAttempt() {
        QuizAttempt attempt = quiz().grade(Map.of("q1", "B", "q2", "T"), Confidence.HIGH, NOW);

        assertEquals(3, attempt.score());
        assertEquals(3, attempt.maxScore());
        assertEquals(1.0, attempt.accuracy(), 1e-9);
    }

    @Test
    void blankAnswersAreWrongButNeverThrow() {
        QuizAttempt attempt = quiz().grade(Map.of(), Confidence.LOW, NOW);

        assertEquals(0, attempt.score());
        assertEquals(0.0, attempt.accuracy());
        assertFalse(attempt.isCorrect("q1"));
    }

    @Test
    void nullAnswerMapIsTolerated() {
        QuizAttempt attempt = quiz().grade(null, Confidence.MEDIUM, NOW);

        assertEquals(0, attempt.score());
        assertEquals(2, attempt.answers().size());
    }

    @Test
    void maxScoreSumsQuestionDifficulty() {
        assertEquals(3, quiz().maxScore());
    }

    @Test
    void aQuizNeedsAtLeastOneQuestion() {
        assertThrows(IllegalArgumentException.class, () -> new Quiz("q", "Empty", List.of()));
    }
}
