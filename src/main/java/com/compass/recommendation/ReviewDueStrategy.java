package com.compass.recommendation;

import java.util.List;

/**
 * Recommends concepts whose mastery has decayed enough to be due for review.
 *
 * <p>Phase 4 implements this.</p>
 */
public final class ReviewDueStrategy implements RecommendationStrategy {

    @Override
    public String name() {
        return "review-due";
    }

    @Override
    public List<Recommendation> recommend(RecommendationContext context) {
        // TODO Phase 4: rank practiced concepts by decay.
        return List.of();
    }
}
