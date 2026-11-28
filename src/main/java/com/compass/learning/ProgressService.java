package com.compass.learning;

import com.compass.domain.Concept;
import com.compass.domain.ConceptGraph;
import com.compass.domain.Course;
import com.compass.domain.LearningGoal;
import com.compass.domain.MasteryRecord;
import com.compass.domain.Student;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Read-only questions about a student's progress.
 *
 * <p>All progress is derived from {@link MasteryRecord}s plus the current time;
 * nothing is cached, so the answer is always consistent with the data.</p>
 */
public final class ProgressService {

    /** ~3 weeks for mastery to halve without practice. */
    public static final double DEFAULT_HALF_LIFE_DAYS = 21.0;

    /** A concept counts as "known" at 60%. */
    public static final double DEFAULT_UNLOCK_THRESHOLD = 0.60;

    private final ConceptGraph graph;
    private final double halfLifeDays;
    private final double unlockThreshold;

    public ProgressService(ConceptGraph graph) {
        this(graph, DEFAULT_HALF_LIFE_DAYS, DEFAULT_UNLOCK_THRESHOLD);
    }

    public ProgressService(ConceptGraph graph, double halfLifeDays, double unlockThreshold) {
        this.graph = Objects.requireNonNull(graph, "graph");
        if (halfLifeDays <= 0) {
            throw new IllegalArgumentException("halfLifeDays must be positive");
        }
        if (unlockThreshold <= 0 || unlockThreshold > 1) {
            throw new IllegalArgumentException("unlockThreshold must be in (0, 1]");
        }
        this.halfLifeDays = halfLifeDays;
        this.unlockThreshold = unlockThreshold;
    }

    public double halfLifeDays() {
        return halfLifeDays;
    }

    public double unlockThreshold() {
        return unlockThreshold;
    }

    /** Mastery after forgetting, in {@code [0, 1]}. */
    public double effectiveMastery(Student student, String conceptId, Instant now) {
        Objects.requireNonNull(student, "student");
        return student.profile().record(conceptId).effectiveMastery(now, halfLifeDays);
    }

    /** True when every prerequisite is at or above the unlock threshold. */
    public boolean prerequisitesSatisfied(Student student, String conceptId, Instant now) {
        for (Concept prerequisite : graph.prerequisitesOf(conceptId)) {
            if (effectiveMastery(student, prerequisite.id(), now) < unlockThreshold) {
                return false;
            }
        }
        return true;
    }

    /**
     * A concept is available when the student already knows it well enough, or
     * when all of its prerequisites are satisfied. The first clause matters:
     * without it a well-practised concept would become "locked" again just
     * because a prerequisite decayed.
     */
    public boolean isUnlocked(Student student, String conceptId, Instant now) {
        return effectiveMastery(student, conceptId, now) >= unlockThreshold
                || prerequisitesSatisfied(student, conceptId, now);
    }

    /** True when at least 20% of the stored mastery has decayed away. */
    public boolean isDueForReview(Student student, String conceptId, Instant now) {
        MasteryRecord record = student.profile().record(conceptId);
        if (!record.isPracticed()) {
            return false;
        }
        double effective = record.effectiveMastery(now, halfLifeDays);
        return effective < record.mastery() * 0.80;
    }

    /** Mean effective mastery over the course's concepts. */
    public double courseProgress(Student student, Course course, Instant now) {
        return student.profile().averageMastery(course.conceptIds(), now, halfLifeDays);
    }

    /** Mean of {@code min(1, effective / target)} across the goal's concepts. */
    public double goalProgress(Student student, LearningGoal goal, Instant now) {
        if (goal.conceptIds().isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (String conceptId : goal.conceptIds()) {
            double effective = effectiveMastery(student, conceptId, now);
            total += Math.min(1.0, effective / goal.targetMastery());
        }
        return total / goal.conceptIds().size();
    }

    /** Whole days since the concept was last practised, or -1 if never. */
    public long daysSincePractice(Student student, String conceptId, Instant now) {
        MasteryRecord record = student.profile().record(conceptId);
        if (!record.isPracticed()) {
            return -1;
        }
        return Duration.between(record.lastPracticed(), now).toDays();
    }

    /**
     * Concepts that would become available if {@code conceptId} reached
     * {@code projectedMastery}.
     *
     * <p>Only direct dependents are returned: a deeper concept still needs its
     * own prerequisite chain, and pretending otherwise would over-promise in
     * the receipt.</p>
     */
    public List<Concept> conceptsUnlockedBy(Student student, String conceptId,
                                            double projectedMastery, Instant now) {
        Objects.requireNonNull(student, "student");
        Objects.requireNonNull(now, "now");
        if (!graph.contains(conceptId)) {
            throw new IllegalArgumentException("Unknown concept: " + conceptId);
        }

        List<Concept> unlocked = new ArrayList<>();
        for (Concept concept : graph.all()) {
            if (!concept.prerequisiteIds().contains(conceptId)) {
                continue;
            }
            if (isUnlocked(student, concept.id(), now)) {
                continue;
            }
            boolean allPrerequisitesMet = true;
            for (Concept prerequisite : graph.prerequisitesOf(concept.id())) {
                double mastery = prerequisite.id().equals(conceptId)
                        ? projectedMastery
                        : effectiveMastery(student, prerequisite.id(), now);
                if (mastery < unlockThreshold) {
                    allPrerequisitesMet = false;
                    break;
                }
            }
            if (allPrerequisitesMet) {
                unlocked.add(concept);
            }
        }
        return unlocked;
    }
}
