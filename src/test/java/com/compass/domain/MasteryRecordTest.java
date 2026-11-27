package com.compass.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MasteryRecordTest {

    private static final Instant NOW = Instant.parse("2026-11-27T09:00:00Z");

    @Test
    void neverPracticedHasZeroEffectiveMastery() {
        assertEquals(0.0, MasteryRecord.unseen().effectiveMastery(NOW, 21));
    }

    @Test
    void oneHalfLifeHalvesMastery() {
        MasteryRecord record = new MasteryRecord(1.0, Confidence.HIGH, NOW.minus(21, ChronoUnit.DAYS), 1);
        assertEquals(0.5, record.effectiveMastery(NOW, 21), 1e-9);
    }

    @Test
    void twoHalfLivesQuarterMastery() {
        MasteryRecord record = new MasteryRecord(1.0, Confidence.HIGH, NOW.minus(42, ChronoUnit.DAYS), 1);
        assertEquals(0.25, record.effectiveMastery(NOW, 21), 1e-9);
    }

    @Test
    void practiceInTheFutureDoesNotDecay() {
        MasteryRecord record = new MasteryRecord(0.7, Confidence.HIGH, NOW.plus(1, ChronoUnit.DAYS), 1);
        assertEquals(0.7, record.effectiveMastery(NOW, 21), 1e-9);
    }

    @Test
    void masteryIsClampedToUnitInterval() {
        MasteryRecord record = MasteryRecord.unseen();

        record.recordPractice(1.7, Confidence.HIGH, NOW);
        assertEquals(1.0, record.mastery());

        record.recordPractice(-0.4, Confidence.LOW, NOW);
        assertEquals(0.0, record.mastery());
    }

    @Test
    void nonPositiveHalfLifeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> MasteryRecord.unseen().effectiveMastery(NOW, 0));
    }
}
