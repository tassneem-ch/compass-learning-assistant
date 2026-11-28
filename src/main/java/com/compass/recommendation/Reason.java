package com.compass.recommendation;

/**
 * One fact behind a recommendation, tagged with its kind.
 *
 * <p>The kind lets the service merge two strategies that point at the same
 * concept: the stronger explanation wins per kind, so the receipt reads like
 * one coherent argument instead of two overlapping ones.</p>
 */
public record Reason(ReasonKind kind, String text) {

    public Reason {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("text must not be blank");
        }
    }

    @Override
    public String toString() {
        return text;
    }
}
