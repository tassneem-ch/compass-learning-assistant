package com.compass.domain.quiz;

import com.compass.domain.Confidence;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A set of questions plus the one operation that matters: grade a set of
 * answers into a {@link QuizAttempt}.
 *
 * <p>Grading is intentionally all-or-nothing per question. Partial credit is
 * not modelled because it would complicate the mastery formula without
 * improving the demo.</p>
 */
public final class Quiz {

    private final String id;
    private final String title;
    private final List<Question> questions;

    public Quiz(String id, String title, List<Question> questions) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("a quiz needs at least one question");
        }
        this.id = id;
        this.title = title;
        this.questions = List.copyOf(questions);
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public List<Question> questions() {
        return questions;
    }

    public int questionCount() {
        return questions.size();
    }

    /** Sum of question difficulties; the denominator for accuracy. */
    public int maxScore() {
        int total = 0;
        for (Question question : questions) {
            total += question.difficulty();
        }
        return total;
    }

    /**
     * Grades the answers. A missing answer is treated as blank (wrong), which
     * keeps the method total: it never throws on user input.
     */
    public QuizAttempt grade(Map<String, String> answersByQuestionId,
                             Confidence confidence, Instant takenAt) {
        List<Answer> graded = new ArrayList<>(questions.size());
        int score = 0;
        for (Question question : questions) {
            String given = answersByQuestionId == null
                    ? ""
                    : answersByQuestionId.getOrDefault(question.id(), "");
            boolean correct = question.isCorrect(given);
            if (correct) {
                score += question.difficulty();
            }
            graded.add(new Answer(question.id(), given, correct));
        }
        return new QuizAttempt(this, graded, score, maxScore(), confidence, takenAt);
    }
}
