package com.compass.domain;

import java.time.LocalDate;
import java.util.Set;

/**
 * A measurable target: reach {@code targetMastery} on every listed concept by
 * {@code deadline}. Goal progress is computed, never stored.
 */
public final class LearningGoal {

    private final String id;
    private final String description;
    private final Set<String> conceptIds;
    private final double targetMastery;
    private final LocalDate deadline;

    public LearningGoal(String id, String description, Set<String> conceptIds,
                        double targetMastery, LocalDate deadline) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
        if (conceptIds == null || conceptIds.isEmpty()) {
            throw new IllegalArgumentException("a goal needs at least one concept");
        }
        if (targetMastery <= 0.0 || targetMastery > 1.0) {
            throw new IllegalArgumentException("targetMastery must be in (0, 1]");
        }
        this.id = id;
        this.description = description;
        this.conceptIds = Set.copyOf(conceptIds);
        this.targetMastery = targetMastery;
        this.deadline = deadline;
    }

    public String id() {
        return id;
    }

    public String description() {
        return description;
    }

    public Set<String> conceptIds() {
        return conceptIds;
    }

    public double targetMastery() {
        return targetMastery;
    }

    public LocalDate deadline() {
        return deadline;
    }
}
