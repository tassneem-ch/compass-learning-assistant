package com.compass.util;

/** Renders a 0..1 fraction as an ASCII bar such as {@code #####-----}. */
public final class TextBar {

    private TextBar() {
    }

    public static String of(double fraction, int width) {
        if (width <= 0) {
            throw new IllegalArgumentException("width must be positive");
        }
        double clamped = Math.max(0.0, Math.min(1.0, fraction));
        int filled = (int) Math.round(clamped * width);
        return "#".repeat(filled) + "-".repeat(width - filled);
    }

    /** Convenience for "42%" without the percent sign formatting noise. */
    public static String percent(double fraction) {
        return Math.round(Math.max(0.0, Math.min(1.0, fraction)) * 100) + "%";
    }
}
