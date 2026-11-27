package com.compass.domain;

import java.util.Set;

/**
 * A piece of learning material attached to one or more concepts.
 *
 * <p>The {@code text} field is what the simulated AI reads when asked to
 * summarize or to generate practice questions, so resources are data, not
 * just labels.</p>
 */
public record LearningResource(
        String id,
        String title,
        ResourceType type,
        int estimatedMinutes,
        String text,
        Set<String> conceptIds) {

    public LearningResource {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        if (estimatedMinutes <= 0) {
            throw new IllegalArgumentException("estimatedMinutes must be positive");
        }
        text = text == null ? "" : text;
        conceptIds = conceptIds == null ? Set.of() : Set.copyOf(conceptIds);
    }
}
