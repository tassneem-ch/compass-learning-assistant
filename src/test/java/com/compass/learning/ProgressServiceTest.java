package com.compass.learning;

import com.compass.domain.Concept;
import com.compass.domain.ConceptGraph;
import com.compass.domain.Confidence;
import com.compass.domain.Course;
import com.compass.domain.LearningGoal;
import com.compass.domain.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-27T09:00:00Z");

    private Concept basics;
    private Concept joins;
    private ProgressService progress;
    private Student student;

    @BeforeEach
    void setUp() {
        basics = new Concept("basics", "Basics");
        joins = new Concept("joins", "Joins").requires(basics);
        ConceptGraph graph = new ConceptGraph().add(basics).add(joins);
        progress = new ProgressService(graph);
        student = new Student("s", "Sam");
    }

    @Test
    void effectiveMasteryDecaysWithTime() {
        student.profile().record("basics")
                .recordPractice(0.8, Confidence.HIGH, NOW.minus(21, ChronoUnit.DAYS));

        assertEquals(0.4, progress.effectiveMastery(student, "basics", NOW), 1e-9);
    }

    @Test
    void prerequisiteBoundaryIsInclusive() {
        student.profile().record("basics").recordPractice(0.599, Confidence.HIGH, NOW);
        assertFalse(progress.isUnlocked(student, "joins", NOW));

        student.profile().record("basics").recordPractice(0.6, Confidence.HIGH, NOW);
        assertTrue(progress.isUnlocked(student, "joins", NOW));
    }

    @Test
    void knownConceptStaysUnlockedWhenPrerequisiteDecays() {
        student.profile().record("joins").recordPractice(0.9, Confidence.HIGH, NOW);
        student.profile().record("basics").recordPractice(0.1, Confidence.LOW, NOW);

        assertTrue(progress.isUnlocked(student, "joins", NOW));
    }

    @Test
    void reviewIsDueAfterEnoughDecay() {
        student.profile().record("basics").recordPractice(0.8, Confidence.HIGH, NOW);
        assertFalse(progress.isDueForReview(student, "basics", NOW));

        student.profile().record("basics")
                .recordPractice(0.8, Confidence.HIGH, NOW.minus(8, ChronoUnit.DAYS));
        assertTrue(progress.isDueForReview(student, "basics", NOW));
    }

    @Test
    void goalProgressIsCappedPerConcept() {
        LearningGoal goal = new LearningGoal("g", "Goal", Set.of("basics"), 0.8,
                LocalDate.of(2026, 12, 1));

        student.profile().record("basics").recordPractice(0.4, Confidence.HIGH, NOW);
        assertEquals(0.5, progress.goalProgress(student, goal, NOW), 1e-9);

        student.profile().record("basics").recordPractice(0.9, Confidence.HIGH, NOW);
        assertEquals(1.0, progress.goalProgress(student, goal, NOW), 1e-9);
    }

    @Test
    void courseProgressAveragesConcepts() {
        Course course = new Course("c", "Course").addConcept(basics).addConcept(joins);

        student.profile().record("basics").recordPractice(0.6, Confidence.HIGH, NOW);
        student.profile().record("joins").recordPractice(0.4, Confidence.HIGH, NOW);

        assertEquals(0.5, progress.courseProgress(student, course, NOW), 1e-9);
    }

    @Test
    void neverPracticedConceptIsNotDueForReview() {
        assertFalse(progress.isDueForReview(student, "basics", NOW));
        assertEquals(0.0, progress.effectiveMastery(student, "basics", NOW));
    }
}
