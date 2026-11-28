package com.compass.ai;

import com.compass.domain.LearningResource;
import com.compass.domain.MasteryRecord;
import com.compass.domain.Student;
import com.compass.domain.quiz.MultipleChoiceQuestion;
import com.compass.domain.quiz.Question;
import com.compass.domain.quiz.TrueFalseQuestion;
import com.compass.util.TextBar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic "AI": template-based question generation and extractive
 * summaries, driven by a seeded {@link Random}.
 *
 * <p>It is honest about being simulated. The seed makes every run reproducible,
 * which is what lets the tests assert exact prompts and answer keys. No network
 * call is made, and no model is loaded.</p>
 */
public final class SimulatedAIService implements AIService {

    /** Ordered swaps that turn a true sentence into a grammatical false one. */
    private static final Map<String, String> FALSE_SWAPS = falseSwaps();

    private final long seed;

    public SimulatedAIService(long seed) {
        this.seed = seed;
    }

    public long seed() {
        return seed;
    }

    @Override
    public List<Question> generateQuestions(LearningResource resource, int count) {
        Objects.requireNonNull(resource, "resource");
        if (count <= 0) {
            return List.of();
        }

        List<String> sentences = AISupport.sentences(resource.text());
        if (sentences.isEmpty()) {
            return List.of();
        }

        String conceptId = AISupport.firstConceptId(resource);
        List<String> pool = AISupport.allContentWords(sentences);
        Random random = new Random(seed * 31 + resource.id().hashCode() + count);

        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < sentences.size(); i++) {
            order.add(i);
        }
        Collections.shuffle(order, random);

        List<Question> questions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String sentence = sentences.get(order.get(i % order.size()));
            int number = questions.size() + 1;

            Question question = i % 2 == 0
                    ? multipleChoice(resource, conceptId, sentence, pool, number, random)
                    : null;
            if (question == null) {
                question = trueFalse(resource, conceptId, sentence, pool, number,
                        i % 4 == 1, random);
            }
            questions.add(question);
        }
        return List.copyOf(questions);
    }

    @Override
    public String summarize(LearningResource resource) {
        Objects.requireNonNull(resource, "resource");
        List<String> sentences = AISupport.sentences(resource.text());
        if (sentences.isEmpty()) {
            return "There is no text to summarize for \"" + resource.title() + "\".";
        }

        Map<String, Integer> frequencies = new LinkedHashMap<>();
        for (String sentence : sentences) {
            for (String word : AISupport.contentWords(sentence)) {
                frequencies.merge(word, 1, Integer::sum);
            }
        }

        List<Integer> ranked = new ArrayList<>();
        for (int i = 0; i < sentences.size(); i++) {
            ranked.add(i);
        }
        ranked.sort(Comparator
                .comparingInt((Integer index) -> score(sentences.get(index), frequencies))
                .reversed()
                .thenComparingInt(index -> index));

        List<Integer> chosen = new ArrayList<>(ranked.subList(0, Math.min(2, sentences.size())));
        Collections.sort(chosen);

        StringBuilder summary = new StringBuilder();
        for (int index : chosen) {
            if (summary.length() > 0) {
                summary.append(' ');
            }
            summary.append(sentences.get(index));
        }
        return shorten(summary.toString(), 280);
    }

    @Override
    public String coachInsight(Student student) {
        Objects.requireNonNull(student, "student");

        Map.Entry<String, MasteryRecord> fragile = AISupport.firstFragile(student);
        if (fragile != null) {
            return "You answered " + AISupport.prettyConcept(fragile.getKey())
                    + " correctly but with low confidence - that fragile knowledge is worth a quick review.";
        }

        Map.Entry<String, MasteryRecord> weakest = AISupport.weakestPracticed(student);
        if (weakest != null) {
            return "Your weakest practised concept is " + AISupport.prettyConcept(weakest.getKey())
                    + " at " + TextBar.percent(weakest.getValue().mastery())
                    + ". A short quiz there will move the needle most.";
        }

        return "No practice history yet - pick one concept and take a short quiz so I can find your weak spots.";
    }

    private static Question multipleChoice(LearningResource resource, String conceptId,
                                           String sentence, List<String> pool, int number,
                                           Random random) {
        List<String> words = AISupport.contentWords(sentence);
        if (words.isEmpty()) {
            return null;
        }

        List<String> unique = new ArrayList<>();
        for (String word : words) {
            if (occurrences(sentence, word) == 1) {
                unique.add(word);
            }
        }
        List<String> candidates = unique.isEmpty() ? words : unique;
        String correct = candidates.get(number % candidates.size());
        List<String> distractors = new ArrayList<>(pool);
        distractors.removeIf(word -> word.equalsIgnoreCase(correct));
        if (distractors.size() < 3) {
            return null;
        }
        Collections.shuffle(distractors, random);

        List<String> options = new ArrayList<>();
        options.add(correct);
        options.addAll(distractors.subList(0, 3));
        Collections.shuffle(options, random);

        String prompt = "Complete the sentence from \"" + resource.title() + "\": \""
                + blank(sentence, correct) + "\"";
        return new MultipleChoiceQuestion(
                "ai-" + resource.id() + "-" + number,
                prompt,
                conceptId,
                2,
                options,
                options.indexOf(correct));
    }

    private static Question trueFalse(LearningResource resource, String conceptId,
                                      String sentence, List<String> pool, int number,
                                      boolean makeFalse, Random random) {
        String statement = sentence;
        boolean correctValue = true;

        if (makeFalse) {
            String falsified = falseStatement(sentence);
            if (falsified != null) {
                statement = falsified;
                correctValue = false;
            } else {
                List<String> words = AISupport.contentWords(sentence);
                List<String> replacements = new ArrayList<>(pool);
                String lower = sentence.toLowerCase(Locale.ROOT);
                replacements.removeIf(word -> lower.contains(word));
                if (!words.isEmpty() && !replacements.isEmpty()) {
                    Collections.shuffle(replacements, random);
                    String original = words.get(random.nextInt(words.size()));
                    statement = replaceWord(sentence, original, replacements.get(0));
                    correctValue = false;
                }
            }
        }

        return new TrueFalseQuestion(
                "ai-" + resource.id() + "-" + number,
                "True or false: \"" + statement + "\"",
                conceptId,
                1,
                correctValue);
    }

    private static String falseStatement(String sentence) {
        for (Map.Entry<String, String> swap : FALSE_SWAPS.entrySet()) {
            Matcher matcher = Pattern.compile("(?i)\\b" + Pattern.quote(swap.getKey()) + "\\b")
                    .matcher(sentence);
            if (matcher.find()) {
                return sentence.substring(0, matcher.start())
                        + swap.getValue()
                        + sentence.substring(matcher.end());
            }
        }
        return null;
    }

    private static int occurrences(String sentence, String word) {
        Matcher matcher = Pattern.compile("(?i)\\b" + Pattern.quote(word) + "\\b")
                .matcher(sentence);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    private static Map<String, String> falseSwaps() {
        Map<String, String> swaps = new LinkedHashMap<>();
        swaps.put("every", "no");
        swaps.put("all", "no");
        swaps.put("always", "never");
        swaps.put("never", "always");
        swaps.put("faster", "slower");
        swaps.put("slower", "faster");
        swaps.put("more", "fewer");
        swaps.put("fewer", "more");
        swaps.put("can", "cannot");
        swaps.put("is", "is not");
        swaps.put("are", "are not");
        return Collections.unmodifiableMap(swaps);
    }

    private static String blank(String sentence, String word) {
        return sentence.replaceAll("(?i)\\b" + Pattern.quote(word) + "\\b", "____");
    }

    private static String replaceWord(String sentence, String original, String replacement) {
        return sentence.replaceAll("(?i)\\b" + Pattern.quote(original) + "\\b", replacement);
    }

    private static int score(String sentence, Map<String, Integer> frequencies) {
        int total = 0;
        for (String word : AISupport.contentWords(sentence)) {
            total += frequencies.getOrDefault(word, 0);
        }
        return total;
    }

    private static String shorten(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        int cut = text.lastIndexOf(' ', maxLength);
        if (cut < 0) {
            cut = maxLength;
        }
        return text.substring(0, cut).trim() + "...";
    }
}
