package com.compass.recommendation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs every strategy, merges candidates per concept and returns the best few.
 *
 * <p>Two strategies often point at the same concept for different reasons. The
 * merge keeps the stronger priority, action and estimate, and merges the
 * reasons by kind so the receipt states each fact once.</p>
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

        Map<String, Recommendation> byConcept = new LinkedHashMap<>();
        for (RecommendationStrategy strategy : strategies) {
            for (Recommendation recommendation : strategy.recommend(context)) {
                byConcept.merge(recommendation.conceptId(), recommendation,
                        RecommendationService::merge);
            }
        }

        List<Recommendation> merged = new ArrayList<>(byConcept.values());
        merged.sort(Comparator.comparingDouble(Recommendation::priority).reversed());
        return merged.size() <= limit
                ? List.copyOf(merged)
                : List.copyOf(merged.subList(0, limit));
    }

    private static Recommendation merge(Recommendation first, Recommendation second) {
        Recommendation stronger = first.priority() >= second.priority() ? first : second;
        Recommendation weaker = stronger == first ? second : first;

        Map<ReasonKind, Reason> reasons = new LinkedHashMap<>();
        for (Reason reason : stronger.reasons()) {
            reasons.put(reason.kind(), reason);
        }
        for (Reason reason : weaker.reasons()) {
            reasons.putIfAbsent(reason.kind(), reason);
        }

        return new Recommendation(
                stronger.conceptId(),
                stronger.conceptName(),
                stronger.action(),
                Math.max(first.priority(), second.priority()),
                stronger.estimatedMinutes(),
                new ArrayList<>(reasons.values()));
    }
}
