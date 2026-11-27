package com.compass.domain.quiz;

import java.util.List;
import java.util.Locale;

/**
 * A question with labelled options. Accepts "B", "b", "2" or " 2 " as the
 * second option; anything else counts as wrong.
 */
public final class MultipleChoiceQuestion extends Question {

    private final List<String> options;
    private final int correctIndex;

    public MultipleChoiceQuestion(String id, String prompt, String conceptId, int difficulty,
                                  List<String> options, int correctIndex) {
        super(id, prompt, conceptId, difficulty);
        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("a multiple-choice question needs at least two options");
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("correctIndex is out of range");
        }
        this.options = List.copyOf(options);
        this.correctIndex = correctIndex;
    }

    public List<String> options() {
        return options;
    }

    public int correctIndex() {
        return correctIndex;
    }

    @Override
    public boolean isCorrect(String answer) {
        String normalized = normalize(answer).toUpperCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return false;
        }
        char first = normalized.charAt(0);
        if (first >= 'A' && first <= 'Z') {
            return (first - 'A') == correctIndex;
        }
        if (Character.isDigit(first)) {
            try {
                return Integer.parseInt(normalized) - 1 == correctIndex;
            } catch (NumberFormatException ignored) {
                return false;
            }
        }
        return false;
    }

    @Override
    public String correctAnswer() {
        return String.valueOf((char) ('A' + correctIndex));
    }

    @Override
    public String render(int number) {
        StringBuilder builder = new StringBuilder();
        builder.append(number).append(") ").append(prompt()).append('\n');
        for (int i = 0; i < options.size(); i++) {
            builder.append("   ").append((char) ('A' + i)).append(") ").append(options.get(i)).append('\n');
        }
        return builder.toString();
    }
}
