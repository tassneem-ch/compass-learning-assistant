package com.compass.recommendation;

import com.compass.domain.Concept;
import com.compass.domain.MasteryRecord;
import com.compass.learning.ProgressService;
import com.compass.util.TextBar;

import java.util.ArrayList;
import java.util.List;

/**
 * Recommends practiced concepts whose mastery has decayed enough to matter.
 *
 * <p>Priority grows with the relative size of the decay, not the absolute one,
 * so a 90% concept that fell to 70% is treated as seriously as a 60% concept
 * that fell to 47%.</p>
 */
public final class ReviewDueStrategy implements RecommendationStrategy {

    @Override
    public String name() {
        return "review-due";
    }

    @Override
    public List<Recommendation> recommend(RecommendationContext context) {
        ProgressService progress = StrategySupport.progress(context);
        List<Recommendation> result = new ArrayList<>();

        for (Concept concept : context.graph().all()) {
            MasteryRecord record = context.student().profile().record(concept.id());
            if (!record.isPracticed()
                    || !progress.isDueForReview(context.student(), concept.id(), context.now())) {
                continue;
            }

            double effective = progress.effectiveMastery(context.student(), concept.id(), context.now());
            double relativeDecay = record.mastery() <= 0
                    ? 0.0
                    : (record.mastery() - effective) / record.mastery();

            boolean inGoal = StrategySupport.inGoal(context, concept.id());
            double priority = 0.45 + 0.35 * relativeDecay;
            if (inGoal) {
                priority += 0.10;
            }
            priority = Math.min(1.0, priority);

            List<Reason> reasons = new ArrayList<>();
            reasons.add(new Reason(ReasonKind.DECAY,
                    "decayed from " + TextBar.percent(record.mastery())
                            + " to " + TextBar.percent(effective)
                            + " (" + progress.daysSincePractice(context.student(), concept.id(), context.now())
                            + " days since practice)"));
            if (inGoal) {
                reasons.add(new Reason(ReasonKind.GOAL,
                        "part of your goal: " + context.goal().description()));
            }

            result.add(new Recommendation(concept.id(), concept.name(), "Review",
                    priority, 15, reasons));
        }
        return result;
    }
}
