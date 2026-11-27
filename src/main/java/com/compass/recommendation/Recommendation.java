package com.compass.recommendation;

import java.util.List;

/**
 * A suggested next action for the student.
 *
 * <p>The {@code reasons} list is the point of this class: the UI can print a
 * receipt instead of an unexplained score, which is what makes the
 * recommendation inspectable and defensible at a demo.</p>
 */
public record Recommendation(
        String conceptId,
        String conceptName,
        String action,
        double priority,
        int estimatedMinutes,
        List<String> reasons) {

    public Recommendation {
        if (conceptId == null || conceptId.isBlank()) {
            throw new IllegalArgumentException("conceptId must not be blank");
        }
        if (conceptName == null || conceptName.isBlank()) {
            throw new IllegalArgumentException("conceptName must not be blank");
        }
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("action must not be blank");
        }
        if (estimatedMinutes <= 0) {
            throw new IllegalArgumentException("estimatedMinutes must be positive");
        }
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
    }
}
