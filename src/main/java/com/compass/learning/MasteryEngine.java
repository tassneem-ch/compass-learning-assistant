package com.compass.learning;

import com.compass.domain.Confidence;
import com.compass.domain.MasteryRecord;
import com.compass.domain.Student;
import com.compass.domain.StudySession;
import com.compass.domain.quiz.Answer;
import com.compass.domain.quiz.Question;
import com.compass.domain.quiz.QuizAttempt;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Turns practice into new mastery values.
 *
 * <p>All formulas live here and nowhere else, so the report, the tests and the
 * behaviour cannot drift apart.</p>
 *
 * <pre>
 * correct:        m' = m + 0.30 * difficulty * (1 - m)
 * wrong:          m' = m - 0.35 * difficulty * m
 * study session:  m' = min(1, m + 0.10 * min(1, minutes / 30))
 * </pre>
 *
 * <p>The starting point is the <em>effective</em> mastery at the time of the
 * attempt, not the stored peak. A concept that decayed from 63% to 48% is
 * updated from 48%, which is what the student actually remembers.</p>
 */
public final class MasteryEngine {

    public static final double GAIN = 0.30;
    public static final double LOSS = 0.35;
    public static final double SESSION_GAIN_PER_30_MIN = 0.10;

    private final ProgressService progress;

    public MasteryEngine(ProgressService progress) {
        this.progress = Objects.requireNonNull(progress, "progress");
    }

    /**
     * Applies every answer in the attempt, grouped by concept.
     *
     * <p>Questions on the same concept are applied in order, so two correct
     * answers move mastery twice. A concept answered entirely correctly with
     * LOW confidence is marked fragile.</p>
     */
    public void apply(Student student, QuizAttempt attempt, Instant now) {
        Objects.requireNonNull(student, "student");
        Objects.requireNonNull(attempt, "attempt");
        Objects.requireNonNull(now, "now");

        Map<String, Question> questionsById = new LinkedHashMap<>();
        for (Question question : attempt.quiz().questions()) {
            questionsById.put(question.id(), question);
        }

        // conceptId -> [correct, total]
        Map<String, int[]> perConcept = new LinkedHashMap<>();
        for (Answer answer : attempt.answers()) {
            Question question = questionsById.get(answer.questionId());
            if (question == null) {
                continue;
            }
            int[] counts = perConcept.computeIfAbsent(question.conceptId(), key -> new int[2]);
            counts[1]++;
            if (answer.correct()) {
                counts[0]++;
            }
        }

        for (Map.Entry<String, int[]> entry : perConcept.entrySet()) {
            String conceptId = entry.getKey();
            int correct = entry.getValue()[0];
            int total = entry.getValue()[1];

            MasteryRecord record = student.profile().record(conceptId);
            double mastery = record.effectiveMastery(now, progress.halfLifeDays());
            for (Answer answer : attempt.answers()) {
                Question question = questionsById.get(answer.questionId());
                if (question == null || !question.conceptId().equals(conceptId)) {
                    continue;
                }
                mastery = answer.correct()
                        ? gain(mastery, question.difficulty())
                        : lose(mastery, question.difficulty());
            }

            boolean fragile = attempt.confidence() == Confidence.LOW && correct == total;
            record.recordPractice(mastery, attempt.confidence(), now, fragile);
        }
    }

    /**
     * A study session refreshes the practice date and adds a small, capped
     * gain. Reading is not the same as being tested, so the gain is
     * deliberately smaller than a correct quiz answer.
     */
    public void applyStudySession(Student student, StudySession session) {
        Objects.requireNonNull(student, "student");
        Objects.requireNonNull(session, "session");

        double gain = SESSION_GAIN_PER_30_MIN * Math.min(1.0, session.minutes() / 30.0);
        for (String conceptId : session.conceptIds()) {
            MasteryRecord record = student.profile().record(conceptId);
            double base = record.effectiveMastery(session.startedAt(), progress.halfLifeDays());
            record.recordPractice(
                    Math.min(1.0, base + gain),
                    record.confidence(),
                    session.startedAt(),
                    record.isFragile());
        }
    }

    /** The gain formula, exposed for what-if projections and tests. */
    public static double masteryAfterCorrectAnswer(double mastery, int difficulty) {
        return gain(mastery, difficulty);
    }

    /** The loss formula, exposed for what-if projections and tests. */
    public static double masteryAfterWrongAnswer(double mastery, int difficulty) {
        return lose(mastery, difficulty);
    }

    private static double gain(double mastery, int difficulty) {
        return clamp(mastery + GAIN * difficulty * (1.0 - mastery));
    }

    private static double lose(double mastery, int difficulty) {
        return clamp(mastery - LOSS * difficulty * mastery);
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
