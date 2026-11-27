package com.compass.domain;

/**
 * A learner. Owns a {@link LearningProfile}; the profile is the only mutable
 * state a student has, and it is reached through composition rather than
 * inheritance.
 */
public final class Student {

    private final String id;
    private final String name;
    private final LearningProfile profile = new LearningProfile();

    public Student(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        this.id = id;
        this.name = name;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public LearningProfile profile() {
        return profile;
    }

    @Override
    public String toString() {
        return name;
    }
}
