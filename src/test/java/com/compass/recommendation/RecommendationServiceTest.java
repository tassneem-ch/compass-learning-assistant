package com.compass.recommendation;

import com.compass.domain.Concept;
import com.compass.domain.ConceptGraph;
import com.compass.domain.Student;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendationServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-27T09:00:00Z");

    @Test
    void returnsTheHighestPriorityCandidatesFirst() {
        RecommendationService service = new RecommendationService(List.of(
                fixed("low", 0.2),
                fixed("high", 0.9)));

        List<Recommendation> result = service.nextSteps(context(), 2);

        assertEquals(2, result.size());
        assertEquals("high", result.get(0).conceptId());
        assertEquals("low", result.get(1).conceptId());
    }

    @Test
    void respectsTheLimit() {
        RecommendationService service = new RecommendationService(List.of(
                fixed("a", 0.1), fixed("b", 0.5), fixed("c", 0.9)));

        List<Recommendation> result = service.nextSteps(context(), 1);

        assertEquals(1, result.size());
        assertEquals("c", result.get(0).conceptId());
    }

    @Test
    void aStrategyThatFindsNothingIsHarmless() {
        RecommendationStrategy empty = new RecommendationStrategy() {
            @Override
            public String name() {
                return "empty";
            }

            @Override
            public List<Recommendation> recommend(RecommendationContext context) {
                return List.of();
            }
        };

        assertTrue(new RecommendationService(List.of(empty)).nextSteps(context(), 3).isEmpty());
    }

    @Test
    void rejectsAnEmptyStrategyList() {
        assertThrows(IllegalArgumentException.class, () -> new RecommendationService(List.of()));
    }

    @Test
    void rejectsANonPositiveLimit() {
        RecommendationService service = new RecommendationService(List.of(fixed("a", 0.5)));

        assertThrows(IllegalArgumentException.class, () -> service.nextSteps(context(), 0));
    }

    private RecommendationContext context() {
        ConceptGraph graph = new ConceptGraph().add(new Concept("c1", "Concept One"));
        return new RecommendationContext(new Student("s", "Sam"), graph, null, NOW);
    }

    private static RecommendationStrategy fixed(String conceptId, double priority) {
        return new RecommendationStrategy() {
            @Override
            public String name() {
                return "fixed-" + conceptId;
            }

            @Override
            public List<Recommendation> recommend(RecommendationContext context) {
                return List.of(new Recommendation(
                        conceptId, "Concept " + conceptId, "Practice", priority, 20,
                        List.of("test reason")));
            }
        };
    }
}
