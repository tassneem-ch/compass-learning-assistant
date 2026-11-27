package com.compass.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * What one student knows about one concept.
 *
 * <p>Mastery is a value in {@code [0, 1]}. The stored value is the mastery at
 * the moment of the last practice; {@link #effectiveMastery(Instant, double)}
 * applies forgetting on top of it. Keeping the two separate means a quiz
 * result is never destroyed by the passage of time.</p>
 */
public final class MasteryRecord {

    private double mastery;
    private Confidence confidence;
    private Instant lastPracticed;
    private int attempts;
    private boolean fragile;

    public MasteryRecord(double mastery, Confidence confidence, Instant lastPracticed, int attempts) {
        this.mastery = clamp(mastery);
        this.confidence = Objects.requireNonNull(confidence, "confidence");
        this.lastPracticed = lastPracticed;
        this.attempts = Math.max(0, attempts);
    }

    /** A concept that has never been practiced. */
    public static MasteryRecord unseen() {
        return new MasteryRecord(0.0, Confidence.LOW, null, 0);
    }

    public double mastery() {
        return mastery;
    }

    public Confidence confidence() {
        return confidence;
    }

    public Instant lastPracticed() {
        return lastPracticed;
    }

    public int attempts() {
        return attempts;
    }

    public boolean isPracticed() {
        return lastPracticed != null;
    }

    /**
     * True when the last attempt was correct but the student felt unsure.
     * Fragile knowledge is the first thing to review.
     */
    public boolean isFragile() {
        return fragile;
    }

    /** Records a new practice event and bumps the attempt counter. */
    public void recordPractice(double newMastery, Confidence newConfidence, Instant at) {
        recordPractice(newMastery, newConfidence, at, false);
    }

    /** Records a new practice event, including whether the knowledge is fragile. */
    public void recordPractice(double newMastery, Confidence newConfidence, Instant at, boolean fragile) {
        this.mastery = clamp(newMastery);
        this.confidence = Objects.requireNonNull(newConfidence, "confidence");
        this.lastPracticed = Objects.requireNonNull(at, "at");
        this.attempts++;
        this.fragile = fragile;
    }

    /**
     * Mastery after forgetting.
     *
     * <p>True half-life decay: after {@code halfLifeDays} the effective
     * mastery is exactly half of the stored value, after two half-lives a
     * quarter, and so on. A record that has never been practiced has an
     * effective mastery of zero.</p>
     */
    public double effectiveMastery(Instant now, double halfLifeDays) {
        Objects.requireNonNull(now, "now");
        if (halfLifeDays <= 0) {
            throw new IllegalArgumentException("halfLifeDays must be positive");
        }
        if (lastPracticed == null) {
            return 0.0;
        }
        double days = Duration.between(lastPracticed, now).toMinutes() / (double) (24 * 60);
        if (days <= 0) {
            return mastery;
        }
        return mastery * Math.pow(0.5, days / halfLifeDays);
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
