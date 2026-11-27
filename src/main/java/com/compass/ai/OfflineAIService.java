package com.compass.ai;

import com.compass.domain.LearningResource;
import com.compass.domain.Student;
import com.compass.domain.quiz.Question;

import java.util.List;

/**
 * Curated fallback used when the primary AI is unavailable.
 *
 * <p>It never touches the network and never throws, so the demo can keep going
 * during an outage. Phase 5 implements the three methods.</p>
 */
public final class OfflineAIService implements AIService {

    @Override
    public List<Question> generateQuestions(LearningResource resource, int count) {
        throw new UnsupportedOperationException("TODO Phase 5: offline question bank");
    }

    @Override
    public String summarize(LearningResource resource) {
        throw new UnsupportedOperationException("TODO Phase 5: offline summary");
    }

    @Override
    public String coachInsight(Student student) {
        throw new UnsupportedOperationException("TODO Phase 5: offline coach insight");
    }
}
