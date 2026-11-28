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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToggleableAIServiceTest {

    private final LearningResource resource = new LearningResource(
            "r-joins", "Joins primer", ResourceType.ARTICLE, 10,
            "A left join keeps every row from the left table. "
                    + "An inner join returns only matching rows.",
            Set.of("sql-joins"));
    private final Student student = new Student("s", "Sam");

    @Test
    void onlineDelegatesToTheWrappedProvider() {
        ToggleableAIService service = new ToggleableAIService(stub("live"));

        assertTrue(service.isAvailable());
        assertEquals("live-summary", service.summarize(resource));
        assertEquals("live-coach", service.coachInsight(student));
    }

    @Test
    void offlineThrowsForEveryCapability() {
        ToggleableAIService service = new ToggleableAIService(stub("live"));
        service.setAvailable(false);

        assertThrows(AIServiceException.class,
                () -> service.generateQuestions(resource, 2));
        assertThrows(AIServiceException.class, () -> service.summarize(resource));
        assertThrows(AIServiceException.class, () -> service.coachInsight(student));
    }

    @Test
    void togglingBackRestoresTheProvider() {
        ToggleableAIService service = new ToggleableAIService(stub("live"));

        assertFalse(service.toggle());
        assertTrue(service.toggle());
        assertEquals("live-summary", service.summarize(resource));
    }

    @Test
    void resilientServiceFallsBackWhenTheProviderIsOffline() {
        ToggleableAIService provider = new ToggleableAIService(new SimulatedAIService(1));
        provider.setAvailable(false);
        ResilientAIService resilient = new ResilientAIService(provider, new OfflineAIService());

        List<Question> questions = resilient.generateQuestions(resource, 2);

        assertFalse(questions.isEmpty());
        assertTrue(resilient.isDegraded());
        assertFalse(resilient.summarize(resource).isBlank());
        assertTrue(resilient.isDegraded());
        assertFalse(resilient.coachInsight(student).isBlank());
        assertTrue(resilient.isDegraded());
    }

    @Test
    void aHealthyPrimaryLeavesTheServiceUndegraded() {
        ToggleableAIService provider = new ToggleableAIService(new SimulatedAIService(1));
        ResilientAIService resilient = new ResilientAIService(provider, new OfflineAIService());

        assertFalse(resilient.generateQuestions(resource, 2).isEmpty());
        assertFalse(resilient.isDegraded());
    }

    private static AIService stub(String tag) {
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
}
