package com.compass.learning;

import com.compass.domain.Student;
import com.compass.domain.quiz.QuizAttempt;

import java.time.Instant;

/**
 * Turns a graded attempt into new mastery values.
 *
 * <p>Phase 3 fills this in. The constants are fixed here so the formula in the
 * report and the formula in the code cannot drift apart.</p>
 *
 * <pre>
 * correct: m' = m + 0.30 * difficulty * (1 - m)
 * wrong:   m' = m - 0.35 * difficulty * m
 * </pre>
 */
public final class MasteryEngine {

    public static final double GAIN = 0.30;
    public static final double LOSS = 0.35;

    /**
     * Applies the attempt to the student's profile.
     *
     * @throws UnsupportedOperationException until Phase 3
     */
    public void apply(Student student, QuizAttempt attempt, Instant now) {
        throw new UnsupportedOperationException("TODO Phase 3: update mastery from a QuizAttempt");
    }
}
