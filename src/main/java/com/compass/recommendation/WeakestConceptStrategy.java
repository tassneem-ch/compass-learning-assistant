package com.compass.recommendation;

import java.util.List;

/**
 * Recommends the concept with the lowest effective mastery that is unlocked
 * and worth practising.
 *
 * <p>Phase 4 implements this.</p>
 */
public final class WeakestConceptStrategy implements RecommendationStrategy {

    @Override
    public String name() {
        return "weakest-concept";
    }

    @Override
    public List<Recommendation> recommend(RecommendationContext context) {
        // TODO Phase 4: rank unlocked concepts by lowest effective mastery.
        return List.of();
    }
}
