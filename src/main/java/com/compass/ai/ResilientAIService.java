package com.compass.ai;

import com.compass.domain.LearningResource;
import com.compass.domain.Student;
import com.compass.domain.quiz.Question;

import java.util.List;
import java.util.Objects;

/**
 * Decorator that tries the primary provider and falls back on
 * {@link AIServiceException}.
 *
 * <p>Only AI-specific failures trigger the fallback; a programming bug
 * ({@code NullPointerException}, {@code UnsupportedOperationException}) is
 * allowed to surface, which is what you want during development.</p>
 */
public final class ResilientAIService implements AIService {

    private final AIService primary;
    private final AIService fallback;
    private boolean degraded;

    public ResilientAIService(AIService primary, AIService fallback) {
        this.primary = Objects.requireNonNull(primary, "primary");
        this.fallback = Objects.requireNonNull(fallback, "fallback");
    }

    /** True when the most recent call had to use the fallback. */
    public boolean isDegraded() {
        return degraded;
    }

    @Override
    public List<Question> generateQuestions(LearningResource resource, int count) {
        try {
            List<Question> result = primary.generateQuestions(resource, count);
            degraded = false;
            return result;
        } catch (AIServiceException unavailable) {
            degraded = true;
            return fallback.generateQuestions(resource, count);
        }
    }

    @Override
    public String summarize(LearningResource resource) {
        try {
            String result = primary.summarize(resource);
            degraded = false;
            return result;
        } catch (AIServiceException unavailable) {
            degraded = true;
            return fallback.summarize(resource);
        }
    }

    @Override
    public String coachInsight(Student student) {
        try {
            String result = primary.coachInsight(student);
            degraded = false;
            return result;
        } catch (AIServiceException unavailable) {
            degraded = true;
            return fallback.coachInsight(student);
        }
    }
}
