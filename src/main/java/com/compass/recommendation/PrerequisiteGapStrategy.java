package com.compass.recommendation;

import com.compass.domain.Concept;
import com.compass.domain.MasteryRecord;
import com.compass.learning.ProgressService;
import com.compass.util.TextBar;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Recommends a prerequisite that is holding other concepts shut.
 *
 * <p>Only <em>unlocked</em> gaps are recommended: telling a student to practise
 * a concept they cannot reach yet would be useless. A gap that blocks a goal
 * concept outranks one that blocks an optional concept.</p>
 */
public final class PrerequisiteGapStrategy implements RecommendationStrategy {

    @Override
    public String name() {
        return "prerequisite-gap";
    }

    @Override
    public List<Recommendation> recommend(RecommendationContext context) {
        ProgressService progress = StrategySupport.progress(context);

        // prerequisite id -> locked concepts it is currently blocking
        Map<String, List<Concept>> blockedBy = new LinkedHashMap<>();
        for (Concept concept : context.graph().all()) {
            if (progress.isUnlocked(context.student(), concept.id(), context.now())) {
                continue;
            }
            for (Concept prerequisite : context.graph().prerequisitesOf(concept.id())) {
                if (progress.effectiveMastery(context.student(), prerequisite.id(), context.now())
                        >= progress.unlockThreshold()) {
                    continue;
                }
                blockedBy.computeIfAbsent(prerequisite.id(), key -> new ArrayList<>()).add(concept);
            }
        }

        List<Recommendation> result = new ArrayList<>();
        for (Map.Entry<String, List<Concept>> entry : blockedBy.entrySet()) {
            Concept gap = context.graph().get(entry.getKey());
            if (!progress.isUnlocked(context.student(), gap.id(), context.now())) {
                continue;
            }

            List<Concept> blocked = entry.getValue();
            boolean gapInGoal = StrategySupport.inGoal(context, gap.id());
            boolean blocksGoal = false;
            for (Concept concept : blocked) {
                if (StrategySupport.inGoal(context, concept.id())) {
                    blocksGoal = true;
                    break;
                }
            }

            double priority = 0.55 + Math.min(0.20, 0.05 * blocked.size());
            if (gapInGoal) {
                priority += 0.15;
            }
            if (blocksGoal) {
                priority += 0.10;
            }
            priority = Math.min(1.0, priority);

            double effective = progress.effectiveMastery(context.student(), gap.id(), context.now());
            MasteryRecord record = context.student().profile().record(gap.id());

            List<Reason> reasons = new ArrayList<>();
            reasons.add(new Reason(ReasonKind.MASTERY,
                    "mastery " + TextBar.percent(effective)
                            + " - needs " + TextBar.percent(progress.unlockThreshold()) + " to unlock"));
            reasons.add(new Reason(ReasonKind.BLOCKING, "blocking " + names(blocked)));
            if (gapInGoal) {
                reasons.add(new Reason(ReasonKind.GOAL,
                        "part of your goal: " + context.goal().description()));
            } else if (blocksGoal) {
                reasons.add(new Reason(ReasonKind.GOAL, "a goal concept depends on it"));
            }
            if (progress.isDueForReview(context.student(), gap.id(), context.now())) {
                reasons.add(new Reason(ReasonKind.DECAY,
                        "decayed from " + TextBar.percent(record.mastery())
                                + " to " + TextBar.percent(effective)
                                + " (" + progress.daysSincePractice(context.student(), gap.id(), context.now())
                                + " days since practice)"));
            }

            result.add(new Recommendation(gap.id(), gap.name(), "Close prerequisite gap",
                    priority, StrategySupport.suggestedMinutes(effective), reasons));
        }
        return result;
    }

    private static String names(List<Concept> concepts) {
        List<String> names = new ArrayList<>();
        for (Concept concept : concepts) {
            names.add(concept.name());
        }
        return String.join(", ", names);
    }
}
