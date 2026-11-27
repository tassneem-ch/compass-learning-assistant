package com.compass.recommendation;

import com.compass.domain.ConceptGraph;
import com.compass.domain.LearningGoal;
import com.compass.domain.Student;

import java.time.Instant;

/**
 * Everything a strategy needs, passed explicitly so strategies stay stateless
 * and easy to unit test.
 *
 * <p>{@code goal} may be null: not every student has an active goal.</p>
 */
public record RecommendationContext(
        Student student,
        ConceptGraph graph,
        LearningGoal goal,
        Instant now) {

    public RecommendationContext {
        if (student == null) {
            throw new IllegalArgumentException("student must not be null");
        }
        if (graph == null) {
            throw new IllegalArgumentException("graph must not be null");
        }
        if (now == null) {
            throw new IllegalArgumentException("now must not be null");
        }
    }

    public boolean hasGoal() {
        return goal != null;
    }
}
