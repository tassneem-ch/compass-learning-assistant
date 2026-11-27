package com.compass.recommendation;

import java.util.List;

/**
 * A pluggable ranking policy.
 *
 * <p>Adding a new policy (for example "exam-countdown aware") means adding one
 * class, not editing the service. That is the extensibility the brief asks
 * for.</p>
 */
public interface RecommendationStrategy {

    /** Stable id used in logs and in the UI. */
    String name();

    /** Candidate actions, unordered or ordered; the service merges and sorts. */
    List<Recommendation> recommend(RecommendationContext context);
}
