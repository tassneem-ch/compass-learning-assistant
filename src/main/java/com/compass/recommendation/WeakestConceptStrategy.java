package com.compass.recommendation;

import com.compass.domain.Concept;
import com.compass.domain.MasteryRecord;
import com.compass.learning.ProgressService;
import com.compass.util.TextBar;

import java.util.ArrayList;
import java.util.List;

/**
 * Recommends the unlocked concept with the lowest effective mastery.
 *
 * <p>This is the "do the obvious thing first" strategy: it never recommends a
 * locked concept, and it skips concepts that are already strong unless they
 * have decayed. Goal concepts get a bonus; a concept with no history is worth
 * less than one the student has already tried and is still weak at.</p>
 */
public final class WeakestConceptStrategy implements RecommendationStrategy {

    private static final double STRONG_ENOUGH = 0.85;
    private static final double PRACTISED_WEIGHT = 0.85;
    private static final double UNSEEN_WEIGHT = 0.55;
    private static final double GOAL_BONUS = 0.15;

    @Override
    public String name() {
        return "weakest-concept";
    }

    @Override
    public List<Recommendation> recommend(RecommendationContext context) {
        ProgressService progress = StrategySupport.progress(context);
        List<Recommendation> result = new ArrayList<>();

        for (Concept concept : context.graph().all()) {
            if (!progress.isUnlocked(context.student(), concept.id(), context.now())) {
                continue;
            }

            MasteryRecord record = context.student().profile().record(concept.id());
            double effective = progress.effectiveMastery(context.student(), concept.id(), context.now());
            boolean due = progress.isDueForReview(context.student(), concept.id(), context.now());
            if (effective >= STRONG_ENOUGH && !due) {
                continue;
            }

            boolean inGoal = StrategySupport.inGoal(context, concept.id());
            double weight = record.isPracticed() ? PRACTISED_WEIGHT : UNSEEN_WEIGHT;
            double priority = (1.0 - effective) * weight;
            if (inGoal) {
                priority += GOAL_BONUS;
            }
            priority = Math.min(1.0, priority);

            List<Reason> reasons = new ArrayList<>();
            if (!record.isPracticed()) {
                reasons.add(new Reason(ReasonKind.NEW, "not started yet"));
            } else {
                reasons.add(new Reason(ReasonKind.MASTERY,
                        "mastery " + TextBar.percent(effective)
                                + " - below the " + TextBar.percent(progress.unlockThreshold())
                                + " threshold"));
            }
            if (inGoal) {
                reasons.add(new Reason(ReasonKind.GOAL,
                        "part of your goal: " + context.goal().description()));
            }
            if (due) {
                reasons.add(new Reason(ReasonKind.DECAY,
                        "decayed from " + TextBar.percent(record.mastery())
                                + " (" + progress.daysSincePractice(context.student(), concept.id(), context.now())
                                + " days since practice)"));
            }

            result.add(new Recommendation(concept.id(), concept.name(), "Practice",
                    priority, StrategySupport.suggestedMinutes(effective), reasons));
        }
        return result;
    }
}
