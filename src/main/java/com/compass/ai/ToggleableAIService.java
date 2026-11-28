package com.compass.ai;

import com.compass.domain.LearningResource;
import com.compass.domain.Student;
import com.compass.domain.quiz.Question;

import java.util.List;
import java.util.Objects;

/**
 * A provider wrapper with a switch, used to rehearse the outage scenario.
 *
 * <p>When the switch is off every call throws {@link AIServiceException}, which
 * is exactly what a real provider would do when it is unreachable. The
 * {@link ResilientAIService} then falls back without the rest of the app
 * knowing or caring which provider answered.</p>
 */
public final class ToggleableAIService implements AIService {

    private final AIService delegate;
    private boolean available;

    public ToggleableAIService(AIService delegate) {
        this(delegate, true);
    }

    public ToggleableAIService(AIService delegate, boolean available) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
        this.available = available;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /** Flips the switch and returns the new state. */
    public boolean toggle() {
        available = !available;
        return available;
    }

    @Override
    public List<Question> generateQuestions(LearningResource resource, int count) {
        requireAvailable();
        return delegate.generateQuestions(resource, count);
    }

    @Override
    public String summarize(LearningResource resource) {
        requireAvailable();
        return delegate.summarize(resource);
    }

    @Override
    public String coachInsight(Student student) {
        requireAvailable();
        return delegate.coachInsight(student);
    }

    private void requireAvailable() {
        if (!available) {
            throw new AIServiceException("simulated provider outage");
        }
    }
}
