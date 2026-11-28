package com.compass.recommendation;

import com.compass.learning.ProgressService;

/** Small shared helpers for the strategies. Package-private on purpose. */
final class StrategySupport {

    private StrategySupport() {
    }

    static ProgressService progress(RecommendationContext context) {
        return new ProgressService(context.graph());
    }

    static boolean inGoal(RecommendationContext context, String conceptId) {
        return context.hasGoal() && context.goal().conceptIds().contains(conceptId);
    }

    static int suggestedMinutes(double mastery) {
        return mastery < 0.4 ? 25 : 20;
    }
}
