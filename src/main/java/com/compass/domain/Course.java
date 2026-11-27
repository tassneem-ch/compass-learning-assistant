package com.compass.domain;

import com.compass.domain.quiz.Quiz;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A course groups the concepts it covers with the resources and quizzes that
 * teach and test them. Composition, not inheritance: a course *has* resources
 * and quizzes.
 */
public final class Course {

    private final String id;
    private final String title;
    private final Set<String> conceptIds = new LinkedHashSet<>();
    private final List<LearningResource> resources = new ArrayList<>();
    private final List<Quiz> quizzes = new ArrayList<>();

    public Course(String id, String title) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        this.id = id;
        this.title = title;
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public Course addConcept(Concept concept) {
        conceptIds.add(Objects.requireNonNull(concept, "concept").id());
        return this;
    }

    public Course addResource(LearningResource resource) {
        resources.add(Objects.requireNonNull(resource, "resource"));
        return this;
    }

    public Course addQuiz(Quiz quiz) {
        quizzes.add(Objects.requireNonNull(quiz, "quiz"));
        return this;
    }

    public Set<String> conceptIds() {
        return Collections.unmodifiableSet(conceptIds);
    }

    public List<LearningResource> resources() {
        return Collections.unmodifiableList(resources);
    }

    public List<Quiz> quizzes() {
        return Collections.unmodifiableList(quizzes);
    }

    @Override
    public String toString() {
        return title;
    }
}
