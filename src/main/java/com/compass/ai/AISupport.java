package com.compass.ai;

import com.compass.domain.LearningResource;
import com.compass.domain.MasteryRecord;
import com.compass.domain.Student;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Small text helpers shared by the simulated and offline providers.
 *
 * <p>Package-private on purpose: the "AI" is a set of deterministic text
 * operations, not a public API the rest of the app should depend on.</p>
 */
final class AISupport {

    private static final Set<String> STOP_WORDS = Set.of(
            "about", "above", "after", "again", "against", "also", "among", "and", "another",
            "any", "are", "because", "been", "before", "being", "between", "both", "but",
            "can", "could", "does", "each", "every", "from", "has", "have", "into", "its",
            "just", "more", "most", "must", "not", "only", "other", "over", "same", "should",
            "some", "such", "than", "that", "the", "their", "them", "then", "there", "these",
            "they", "this", "those", "through", "under", "until", "very", "was", "were",
            "what", "when", "where", "which", "while", "with", "would", "your", "you");

    private AISupport() {
    }

    /** Splits prose into trimmed sentences, keeping the final punctuation. */
    static List<String> sentences(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String normalized = text.replaceAll("\\s+", " ").trim();
        List<String> result = new ArrayList<>();
        for (String sentence : normalized.split("(?<=[.!?])\\s+")) {
            String trimmed = sentence.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    /** Content words (letters only, length 4+, not stop words), lower-cased and deduped. */
    static List<String> contentWords(String sentence) {
        Set<String> words = new LinkedHashSet<>();
        for (String raw : sentence.split("[^A-Za-z]+")) {
            String word = raw.toLowerCase(Locale.ROOT);
            if (word.length() >= 4 && !STOP_WORDS.contains(word)) {
                words.add(word);
            }
        }
        return new ArrayList<>(words);
    }

    static List<String> allContentWords(List<String> sentences) {
        Set<String> words = new LinkedHashSet<>();
        for (String sentence : sentences) {
            words.addAll(contentWords(sentence));
        }
        return new ArrayList<>(words);
    }

    /**
     * A deterministic concept id for generated questions: the alphabetically
     * first id, or {@code general} when the resource has none. Sorting matters
     * because {@link Set#of} iteration order is unspecified.
     */
    static String firstConceptId(LearningResource resource) {
        return new TreeSet<>(resource.conceptIds()).stream().findFirst().orElse("general");
    }

    /** The first concept id the offline bank actually knows about, or {@code null}. */
    static String knownConceptId(LearningResource resource, Set<String> known) {
        for (String conceptId : new TreeSet<>(resource.conceptIds())) {
            if (known.contains(conceptId)) {
                return conceptId;
            }
        }
        return null;
    }

    /** Turns {@code sql-joins} into {@code Sql Joins} for prose. */
    static String prettyConcept(String conceptId) {
        String[] parts = conceptId.split("[-_]");
        List<String> words = new ArrayList<>();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            words.add(Character.toUpperCase(part.charAt(0)) + part.substring(1));
        }
        return words.isEmpty() ? conceptId : String.join(" ", words);
    }

    /** The practised concept with the lowest stored mastery, or {@code null}. */
    static Map.Entry<String, MasteryRecord> weakestPracticed(Student student) {
        return student.profile().records().entrySet().stream()
                .filter(entry -> entry.getValue().isPracticed())
                .min(Comparator.comparingDouble(entry -> entry.getValue().mastery()))
                .orElse(null);
    }

    /** A practised concept marked fragile, preferring the highest mastery. */
    static Map.Entry<String, MasteryRecord> firstFragile(Student student) {
        return student.profile().records().entrySet().stream()
                .filter(entry -> entry.getValue().isPracticed() && entry.getValue().isFragile())
                .max(Comparator.comparingDouble(entry -> entry.getValue().mastery()))
                .orElse(null);
    }
}
