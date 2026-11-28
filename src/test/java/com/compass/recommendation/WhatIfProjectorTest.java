package com.compass.recommendation;

import com.compass.domain.Concept;
import com.compass.domain.ConceptGraph;
import com.compass.domain.Confidence;
import com.compass.domain.Student;
import com.compass.learning.ProgressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WhatIfProjectorTest {

    private static final Instant NOW = Instant.parse("2026-11-27T09:00:00Z");

    private ProgressService progress;
    private WhatIfProjector projector;
    private Student student;

    @BeforeEach
    void setUp() {
        Concept basics = new Concept("basics", "Basics");
        Concept joins = new Concept("joins", "Joins").requires(basics);
        ConceptGraph graph = new ConceptGraph().add(basics).add(joins);
        progress = new ProgressService(graph);
        projector = new WhatIfProjector(progress, graph);
        student = new Student("s", "Sam");
    }

    @Test
    void projectsTheGainOfOneCorrectMediumQuestion() {
        student.profile().record("basics").recordPractice(0.5, Confidence.HIGH, NOW);

        Projection projection = projector.projectCorrectAnswer(student, "basics", 2, NOW);

        assertEquals(0.5, projection.before(), 1e-9);
        assertEquals(0.8, projection.after(), 1e-9);
        assertEquals(0.3, projection.delta(), 1e-9);
    }

    @Test
    void reportsDirectConceptsThatWouldUnlock() {
        student.profile().record("basics").recordPractice(0.5, Confidence.HIGH, NOW);

        Projection projection = projector.projectCorrectAnswer(student, "basics", 2, NOW);

        assertEquals(List.of("Joins"), projection.unlockedConcepts());
    }

    @Test
    void aProjectionBelowTheThresholdUnlocksNothing() {
        student.profile().record("basics").recordPractice(0.1, Confidence.HIGH, NOW);

        Projection projection = projector.projectCorrectAnswer(student, "basics", 1, NOW);

        assertEquals(0.37, projection.after(), 1e-9);
        assertTrue(projection.unlockedConcepts().isEmpty());
    }

    @Test
    void projectionDoesNotMutateTheStudent() {
        student.profile().record("basics").recordPractice(0.5, Confidence.HIGH, NOW);

        projector.projectCorrectAnswer(student, "basics", 2, NOW);

        assertEquals(0.5, student.profile().record("basics").mastery(), 1e-9);
    }

    @Test
    void unknownConceptIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> projector.projectCorrectAnswer(student, "missing", 2, NOW));
    }
}
