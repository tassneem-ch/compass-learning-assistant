package com.compass.domain.quiz;

import com.compass.domain.Confidence;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * The immutable result of taking a quiz: what was answered, what was right,
 * and how confident the student felt.
 */
public final class QuizAttempt {

    private final Quiz quiz;
    private final List<Answer> answers;
    private final int score;
    private final int maxScore;
    private final Confidence confidence;
    private final Instant takenAt;

    QuizAttempt(Quiz quiz, List<Answer> answers, int score, int maxScore,
                Confidence confidence, Instant takenAt) {
        this.quiz = Objects.requireNonNull(quiz, "quiz");
        this.answers = List.copyOf(answers);
        this.score = score;
        this.maxScore = maxScore;
        this.confidence = Objects.requireNonNull(confidence, "confidence");
        this.takenAt = Objects.requireNonNull(takenAt, "takenAt");
    }

    public Quiz quiz() {
        return quiz;
    }

    public List<Answer> answers() {
        return answers;
    }

    public int score() {
        return score;
    }

    public int maxScore() {
        return maxScore;
    }

    public Confidence confidence() {
        return confidence;
    }

    public Instant takenAt() {
        return takenAt;
    }

    /** Score in {@code [0, 1]}; an empty quiz scores 0 rather than dividing by zero. */
    public double accuracy() {
        return maxScore == 0 ? 0.0 : (double) score / maxScore;
    }

    public boolean isCorrect(String questionId) {
        for (Answer answer : answers) {
            if (answer.questionId().equals(questionId)) {
                return answer.correct();
            }
        }
        return false;
    }
}
