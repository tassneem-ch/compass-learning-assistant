package com.compass.recommendation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Runs every strategy, merges the candidates and returns the best few.
 *
 * <p>The service knows nothing about *how* a strategy ranks; it only knows the
 * contract. That separation is what makes the strategies swappable.</p>
 */
public final class RecommendationService {

    private final List<RecommendationStrategy> strategies;

    public RecommendationService(List<RecommendationStrategy> strategies) {
        if (strategies == null || strategies.isEmpty()) {
            throw new IllegalArgumentException("at least one strategy is required");
        }
        this.strategies = List.copyOf(strategies);
    }

    public static RecommendationService withDefaults() {
        return new RecommendationService(List.of(
                new WeakestConceptStrategy(),
                new PrerequisiteGapStrategy(),
                new ReviewDueStrategy()));
    }

    public List<RecommendationStrategy> strategies() {
        return strategies;
    }

    public List<Recommendation> nextSteps(RecommendationContext context, int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }
        List<Recommendation> merged = new ArrayList<>();
        for (RecommendationStrategy strategy : strategies) {
            merged.addAll(strategy.recommend(context));
        }
        merged.sort(Comparator.comparingDouble(Recommendation::priority).reversed());
        return merged.size() <= limit
                ? List.copyOf(merged)
                : List.copyOf(merged.subList(0, limit));
    }
}
