package com.compass.recommendation;

import java.util.List;

/**
 * The result of a what-if simulation: what mastery would be after one correct
 * answer, and which concepts would become available as a result.
 */
public record Projection(double before, double after, int difficulty, List<String> unlockedConcepts) {

    public Projection {
        if (difficulty < 1 || difficulty > 3) {
            throw new IllegalArgumentException("difficulty must be between 1 and 3");
        }
        unlockedConcepts = unlockedConcepts == null ? List.of() : List.copyOf(unlockedConcepts);
    }

    public double delta() {
        return after - before;
    }
}
