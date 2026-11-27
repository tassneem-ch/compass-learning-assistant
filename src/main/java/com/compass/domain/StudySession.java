package com.compass.domain;

import java.time.Instant;
import java.util.Set;

/**
 * A completed block of study. Sessions are the evidence that time was spent,
 * which is what keeps decay honest.
 */
public record StudySession(Instant startedAt, int minutes, Set<String> conceptIds) {

    public StudySession {
        if (startedAt == null) {
            throw new IllegalArgumentException("startedAt must not be null");
        }
        if (minutes <= 0) {
            throw new IllegalArgumentException("minutes must be positive");
        }
        conceptIds = conceptIds == null ? Set.of() : Set.copyOf(conceptIds);
    }
}
