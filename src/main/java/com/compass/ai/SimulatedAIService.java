package com.compass.ai;

import com.compass.domain.LearningResource;
import com.compass.domain.Student;
import com.compass.domain.quiz.Question;

import java.util.List;

/**
 * Deterministic "AI": template-based question generation and extractive
 * summaries, driven by a seeded {@link java.util.Random}.
 *
 * <p>It is honest about being simulated, and the seed makes it reproducible in
 * tests. Phase 5 implements the three methods.</p>
 */
public final class SimulatedAIService implements AIService {

    private final long seed;

    public SimulatedAIService(long seed) {
        this.seed = seed;
    }

    public long seed() {
        return seed;
    }

    @Override
    public List<Question> generateQuestions(LearningResource resource, int count) {
        throw new UnsupportedOperationException("TODO Phase 5: template-based question generation");
    }

    @Override
    public String summarize(LearningResource resource) {
        throw new UnsupportedOperationException("TODO Phase 5: extractive summary");
    }

    @Override
    public String coachInsight(Student student) {
        throw new UnsupportedOperationException("TODO Phase 5: coach insight");
    }
}
