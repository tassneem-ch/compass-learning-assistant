package com.compass.domain.quiz;

import java.util.Locale;

/** A true/false item. Accepts anything starting with T or F, case-insensitive. */
public final class TrueFalseQuestion extends Question {

    private final boolean correctValue;

    public TrueFalseQuestion(String id, String prompt, String conceptId, int difficulty,
                             boolean correctValue) {
        super(id, prompt, conceptId, difficulty);
        this.correctValue = correctValue;
    }

    public boolean correctValue() {
        return correctValue;
    }

    @Override
    public boolean isCorrect(String answer) {
        String normalized = normalize(answer).toUpperCase(Locale.ROOT);
        if (normalized.startsWith("T")) {
            return correctValue;
        }
        if (normalized.startsWith("F")) {
            return !correctValue;
        }
        return false;
    }

    @Override
    public String correctAnswer() {
        return correctValue ? "TRUE" : "FALSE";
    }

    @Override
    public String render(int number) {
        return number + ") [TRUE / FALSE] " + prompt() + "\n";
    }
}
