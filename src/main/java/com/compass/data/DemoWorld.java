package com.compass.data;

import com.compass.domain.ConceptGraph;
import com.compass.domain.Course;
import com.compass.domain.LearningGoal;
import com.compass.domain.Student;

import java.time.Clock;
import java.util.List;

/**
 * Everything the console needs, assembled once at startup.
 *
 * <p>Passing this around instead of using singletons keeps the app testable:
 * a test can build its own world with a fixed {@link Clock}.</p>
 */
public record DemoWorld(
        Student student,
        List<Course> courses,
        ConceptGraph graph,
        LearningGoal goal,
        Clock clock) {

    public DemoWorld {
        if (student == null) {
            throw new IllegalArgumentException("student must not be null");
        }
        if (graph == null) {
            throw new IllegalArgumentException("graph must not be null");
        }
        if (clock == null) {
            throw new IllegalArgumentException("clock must not be null");
        }
        courses = courses == null ? List.of() : List.copyOf(courses);
    }
}
