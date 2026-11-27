package com.compass.recommendation;

import java.util.List;

/**
 * Recommends a concept that sits just behind a locked one: fixing the
 * prerequisite unlocks the most downstream material.
 *
 * <p>Phase 4 implements this.</p>
 */
public final class PrerequisiteGapStrategy implements RecommendationStrategy {

    @Override
    public String name() {
        return "prerequisite-gap";
    }

    @Override
    public List<Recommendation> recommend(RecommendationContext context) {
        // TODO Phase 4: find prerequisites blocking the most concepts.
        return List.of();
    }
}
