package com.compass.domain.quiz;

/**
 * A single quiz item.
 *
 * <p>The base class owns identity, the prompt, the concept it tests and its
 * difficulty; subclasses own only how an answer is interpreted. That is the
 * template-method idea in its smallest useful form: {@link #isCorrect(String)}
 * is the hook, everything else is shared.</p>
 */
public abstract class Question {

    private final String id;
    private final String prompt;
    private final String conceptId;
    private final int difficulty;

    protected Question(String id, String prompt, String conceptId, int difficulty) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("prompt must not be blank");
        }
        if (conceptId == null || conceptId.isBlank()) {
            throw new IllegalArgumentException("conceptId must not be blank");
        }
        if (difficulty < 1 || difficulty > 3) {
            throw new IllegalArgumentException("difficulty must be between 1 and 3");
        }
        this.id = id;
        this.prompt = prompt;
        this.conceptId = conceptId;
        this.difficulty = difficulty;
    }

    public String id() {
        return id;
    }

    public String prompt() {
        return prompt;
    }

    public String conceptId() {
        return conceptId;
    }

    /** 1 = easy, 2 = medium, 3 = hard. Used as the score weight. */
    public int difficulty() {
        return difficulty;
    }

    /** Interprets a raw answer string. Blank or malformed input is wrong, never an exception. */
    public abstract boolean isCorrect(String answer);

    /** Canonical form of the right answer, for feedback. */
    public abstract String correctAnswer();

    /** Human-readable form used by the console. */
    public abstract String render(int number);

    protected static String normalize(String answer) {
        return answer == null ? "" : answer.trim();
    }
}
