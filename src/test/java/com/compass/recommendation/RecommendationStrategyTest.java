package com.compass.recommendation;

import com.compass.domain.Concept;
import com.compass.domain.ConceptGraph;
import com.compass.domain.Confidence;
import com.compass.domain.LearningGoal;
import com.compass.domain.Student;
import com.compass.learning.ProgressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendationStrategyTest {

    private static final Instant NOW = Instant.parse("2026-11-27T09:00:00Z");

    private Concept basics;
    private Concept joins;
    private Concept advanced;
    private ConceptGraph graph;
    private Student student;

    @BeforeEach
    void setUp() {
        basics = new Concept("basics", "Basics");
        joins = new Concept("joins", "Joins").requires(basics);
        advanced = new Concept("advanced", "Advanced").requires(joins);
        graph = new ConceptGraph().add(basics).add(joins).add(advanced);
        student = new Student("s", "Sam");
    }

    private RecommendationContext context(LearningGoal goal) {
        return new RecommendationContext(student, graph, goal, NOW);
    }

    private LearningGoal goalOn(String conceptId) {
        return new LearningGoal("g", "Exam", Set.of(conceptId), 0.8, LocalDate.of(2026, 12, 10));
    }

    private static List<String> texts(Recommendation recommendation) {
        return recommendation.reasons().stream().map(Reason::text).toList();
    }

    @Test
    void weakestConceptNeverRecommendsALockedConcept() {
        student.profile().record("basics").recordPractice(0.3, Confidence.MEDIUM, NOW);

        List<Recommendation> result = new WeakestConceptStrategy().recommend(context(null));

        assertEquals(1, result.size());
        assertEquals("basics", result.get(0).conceptId());
    }

    @Test
    void goalConceptsGetABonusAndAReason() {
        student.profile().record("basics").recordPractice(0.3, Confidence.MEDIUM, NOW);

        Recommendation withGoal = new WeakestConceptStrategy().recommend(context(goalOn("basics"))).get(0);
        Recommendation withoutGoal = new WeakestConceptStrategy().recommend(context(null)).get(0);

        assertTrue(withGoal.priority() > withoutGoal.priority());
        assertTrue(texts(withGoal).contains("part of your goal: Exam"));
    }

    @Test
    void newConceptIsExplainedAsNotStarted() {
        List<Recommendation> result = new WeakestConceptStrategy().recommend(context(null));

        Recommendation basicsRecommendation = result.stream()
                .filter(recommendation -> recommendation.conceptId().equals("basics"))
                .findFirst()
                .orElseThrow();

        assertTrue(texts(basicsRecommendation).contains("not started yet"));
    }

    @Test
    void prerequisiteGapRecommendsTheUnlockedGapOnly() {
        student.profile().record("basics").recordPractice(0.3, Confidence.MEDIUM, NOW);

        List<Recommendation> result = new PrerequisiteGapStrategy().recommend(context(null));

        assertEquals(1, result.size());
        assertEquals("basics", result.get(0).conceptId());
        assertTrue(texts(result.get(0)).stream().anyMatch(text -> text.contains("Joins")));
    }

    @Test
    void prerequisiteGapSkipsASatisfiedPrerequisite() {
        student.profile().record("basics").recordPractice(0.8, Confidence.HIGH, NOW);
        student.profile().record("joins").recordPractice(0.2, Confidence.LOW, NOW);

        List<Recommendation> result = new PrerequisiteGapStrategy().recommend(context(null));

        assertEquals(1, result.size());
        assertEquals("joins", result.get(0).conceptId());
    }

    @Test
    void reviewDueFindsDecayedConceptsOnly() {
        student.profile().record("basics")
                .recordPractice(0.8, Confidence.HIGH, NOW.minus(21, ChronoUnit.DAYS));
        student.profile().record("joins").recordPractice(0.8, Confidence.HIGH, NOW);

        List<Recommendation> result = new ReviewDueStrategy().recommend(context(null));

        assertEquals(1, result.size());
        assertEquals("basics", result.get(0).conceptId());
        assertTrue(texts(result.get(0)).stream().anyMatch(text -> text.startsWith("decayed from")));
    }

    @Test
    void reviewDueIgnoresNeverPracticedConcepts() {
        assertTrue(new ReviewDueStrategy().recommend(context(null)).isEmpty());
    }

    @Test
    void defaultsPutTheBlockingGoalPrerequisiteFirst() {
        student.profile().record("basics").recordPractice(0.3, Confidence.MEDIUM, NOW);

        List<Recommendation> result = RecommendationService.withDefaults()
                .nextSteps(context(goalOn("advanced")), 3);

        assertEquals("basics", result.get(0).conceptId());
        assertTrue(texts(result.get(0)).stream().anyMatch(text -> text.contains("blocking")));
    }
}
