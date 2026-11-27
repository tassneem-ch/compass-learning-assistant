package com.compass.domain;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The student's private knowledge state: one {@link MasteryRecord} per concept.
 *
 * <p>Records are created lazily on first access so callers never have to
 * null-check. The map is exposed read-only.</p>
 */
public final class LearningProfile {

    private final Map<String, MasteryRecord> records = new LinkedHashMap<>();

    public MasteryRecord record(String conceptId) {
        return records.computeIfAbsent(conceptId, id -> MasteryRecord.unseen());
    }

    public boolean hasRecord(String conceptId) {
        return records.containsKey(conceptId);
    }

    public Map<String, MasteryRecord> records() {
        return Collections.unmodifiableMap(records);
    }

    /** Mean effective mastery across the given concepts, in {@code [0, 1]}. */
    public double averageMastery(Collection<String> conceptIds, Instant now, double halfLifeDays) {
        if (conceptIds == null || conceptIds.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (String conceptId : conceptIds) {
            total += record(conceptId).effectiveMastery(now, halfLifeDays);
        }
        return total / conceptIds.size();
    }
}
