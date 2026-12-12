import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

/**
 * Filtering and shuffling helpers for the question bank.
 *
 * Day 2: pick questions by category and/or difficulty, list the
 * categories and difficulties that actually exist in the bank, and
 * shuffle a copy of a question list before a quiz so the bank's own
 * order is never changed.
 */
public final class QuizFilter {

    private QuizFilter() {
        // Utility class — no instances.
    }

    /**
     * Questions matching both filters. A null, blank or "All" filter
     * matches everything, and matching ignores case, so "java",
     * "Java" and " JAVA " all find the Java questions.
     */
    public static List<Question> filter(List<Question> bank, String category, String difficulty) {
        List<Question> result = new ArrayList<>();
        for (Question q : bank) {
            if (q.matchesCategory(category) && q.matchesDifficulty(difficulty)) {
                result.add(q);
            }
        }
        return result;
    }

    /** Distinct categories present in the bank, sorted alphabetically. */
    public static List<String> categories(List<Question> bank) {
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Question q : bank) {
            names.add(q.getCategory());
        }
        return new ArrayList<>(names);
    }

    /**
     * Distinct difficulties present in the bank, in Easy, Medium, Hard
     * order first (any custom difficulty follows alphabetically).
     */
    public static List<String> difficulties(List<Question> bank) {
        List<String> order = List.of("Easy", "Medium", "Hard");
        TreeSet<String> found = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Question q : bank) {
            found.add(q.getDifficulty());
        }
        List<String> result = new ArrayList<>();
        for (String level : order) {
            if (found.removeIf(level::equalsIgnoreCase)) {
                result.add(level);
            }
        }
        result.addAll(found);
        return result;
    }

    /** How many questions in the bank match both filters. */
    public static int count(List<Question> bank, String category, String difficulty) {
        return filter(bank, category, difficulty).size();
    }

    /** A shuffled copy of the list — the original order is untouched. */
    public static List<Question> shuffled(List<Question> questions) {
        return shuffled(questions, new Random());
    }

    /** Shuffled copy with a caller-supplied Random (handy for testing). */
    public static List<Question> shuffled(List<Question> questions, Random random) {
        List<Question> copy = new ArrayList<>(questions);
        Collections.shuffle(copy, random);
        return copy;
    }
}
