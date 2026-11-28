package com.compass.recommendation;

import com.compass.domain.Concept;
import com.compass.domain.ConceptGraph;
import com.compass.domain.Student;
import com.compass.learning.MasteryEngine;
import com.compass.learning.ProgressService;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Answers "what happens if I answer one more question correctly?" without
 * mutating the student.
 *
 * <p>It reuses {@link MasteryEngine}'s public formula, so the promise on screen
 * and the real update can never disagree.</p>
 */
public final class WhatIfProjector {

    private final ProgressService progress;
    private final ConceptGraph graph;

    public WhatIfProjector(ProgressService progress, ConceptGraph graph) {
        this.progress = Objects.requireNonNull(progress, "progress");
        this.graph = Objects.requireNonNull(graph, "graph");
    }

    public Projection projectCorrectAnswer(Student student, String conceptId, int difficulty, Instant now) {
        Objects.requireNonNull(student, "student");
        Objects.requireNonNull(now, "now");
        if (!graph.contains(conceptId)) {
            throw new IllegalArgumentException("Unknown concept: " + conceptId);
        }

        double before = progress.effectiveMastery(student, conceptId, now);
        double after = MasteryEngine.masteryAfterCorrectAnswer(before, difficulty);

        List<String> unlocked = new ArrayList<>();
        for (Concept concept : progress.conceptsUnlockedBy(student, conceptId, after, now)) {
            unlocked.add(concept.name());
        }
        return new Projection(before, after, difficulty, unlocked);
    }
}
