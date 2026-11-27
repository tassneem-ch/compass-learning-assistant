package com.compass.ai;

import com.compass.domain.LearningResource;
import com.compass.domain.ResourceType;
import com.compass.domain.Student;
import com.compass.domain.quiz.Question;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResilientAIServiceTest {

    private final LearningResource resource = new LearningResource(
            "r1", "Resource", ResourceType.ARTICLE, 5, "Some text.", Set.of("c1"));
    private final Student student = new Student("s", "Sam");

    @Test
    void fallsBackWhenThePrimaryFails() {
        ResilientAIService service = new ResilientAIService(broken(), working("offline"));

        assertEquals("offline-summary", service.summarize(resource));
        assertTrue(service.isDegraded());

        assertEquals("offline-coach", service.coachInsight(student));
        assertTrue(service.isDegraded());

        assertTrue(service.generateQuestions(resource, 2).isEmpty());
        assertTrue(service.isDegraded());
    }

    @Test
    void healthyPrimaryIsNotDegraded() {
        ResilientAIService service = new ResilientAIService(working("live"), working("offline"));

        assertEquals("live-summary", service.summarize(resource));

        assertFalse(service.isDegraded());
    }

    @Test
    void recoveryClearsTheDegradedFlag() {
        ResilientAIService service = new ResilientAIService(broken(), working("offline"));
        service.summarize(resource);
        assertTrue(service.isDegraded());

        ResilientAIService healthy = new ResilientAIService(working("live"), working("offline"));
        healthy.summarize(resource);

        assertFalse(healthy.isDegraded());
    }

    private static AIService working(String tag) {
        return new AIService() {
            @Override
            public List<Question> generateQuestions(LearningResource resource, int count) {
                return List.of();
            }

            @Override
            public String summarize(LearningResource resource) {
                return tag + "-summary";
            }

            @Override
            public String coachInsight(Student student) {
                return tag + "-coach";
            }
        };
    }

    private static AIService broken() {
        return new AIService() {
            @Override
            public List<Question> generateQuestions(LearningResource resource, int count) {
                throw new AIServiceException("provider down");
            }

            @Override
            public String summarize(LearningResource resource) {
                throw new AIServiceException("provider down");
            }

            @Override
            public String coachInsight(Student student) {
                throw new AIServiceException("provider down");
            }
        };
    }
}
