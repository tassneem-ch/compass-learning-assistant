package com.compass.domain.quiz;

/**
 * One graded answer. Immutable, so a {@link QuizAttempt} can be kept as a
 * historical record without defensive copying.
 */
public record Answer(String questionId, String given, boolean correct) {

    public Answer {
        if (questionId == null || questionId.isBlank()) {
            throw new IllegalArgumentException("questionId must not be blank");
        }
        given = given == null ? "" : given;
    }
}
