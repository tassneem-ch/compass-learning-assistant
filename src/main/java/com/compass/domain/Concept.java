package com.compass.domain;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A single thing that can be learned (for example "SQL Joins").
 *
 * <p>A concept knows its own identity and which concepts must be mastered
 * before it can be unlocked. It deliberately holds no mastery data: mastery
 * belongs to the student, not to the subject.</p>
 */
public final class Concept {

    private final String id;
    private final String name;
    private final Set<String> prerequisiteIds = new LinkedHashSet<>();

    public Concept(String id, String name) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    /** Unmodifiable view of the ids this concept depends on. */
    public Set<String> prerequisiteIds() {
        return Collections.unmodifiableSet(prerequisiteIds);
    }

    /** Fluent declaration: {@code new Concept("b", "B").requires(a)}. */
    public Concept requires(Concept... prerequisites) {
        for (Concept prerequisite : prerequisites) {
            prerequisiteIds.add(Objects.requireNonNull(prerequisite, "prerequisite").id());
        }
        return this;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Concept concept && id.equals(concept.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
