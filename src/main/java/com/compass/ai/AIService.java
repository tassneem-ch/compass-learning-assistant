package com.compass.ai;

import com.compass.domain.LearningResource;
import com.compass.domain.Student;
import com.compass.domain.quiz.Question;

import java.util.List;

/**
 * The only thing the rest of the app knows about "AI".
 *
 * <p>Because this is an interface, the simulated implementation, an offline
 * fallback and a future HTTP provider are interchangeable. No other class needs
 * to change when the provider does.</p>
 */
public interface AIService {

    /** Generates up to {@code count} practice questions for a resource. */
    List<Question> generateQuestions(LearningResource resource, int count);

    /** Returns a short summary of the resource text. */
    String summarize(LearningResource resource);

    /** Returns one short coaching sentence for the student. */
    String coachInsight(Student student);
}
