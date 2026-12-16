import java.util.List;

/**
 * Shared input checks for the quiz app (Day 6).
 *
 * Pure helpers with no console I/O, so the rules for question numbers,
 * difficulty names, duplicate options and duplicate question text live
 * in one place and can be checked without driving the menu.
 */
public final class InputValidator {

    private InputValidator() {
        // Utility class — no instances.
    }

    /**
     * Parses a 1-based question number typed at the menu.
     *
     * @return the zero-based index into a list of {@code size} questions,
     *         or -1 when the input is blank, not a whole number, or out
     *         of range. "0" also returns -1 and is used as "cancel".
     */
    public static int parseQuestionIndex(String input, int size) {
        if (input == null || input.isBlank() || size <= 0) {
            return -1;
        }
        try {
            int number = Integer.parseInt(input.trim());
            return (number >= 1 && number <= size) ? number - 1 : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** True for Easy / Medium / Hard in any casing; blank is not valid here. */
    public static boolean isValidDifficulty(String difficulty) {
        if (difficulty == null) {
            return false;
        }
        String value = difficulty.trim();
        return value.equalsIgnoreCase("easy")
                || value.equalsIgnoreCase("medium")
                || value.equalsIgnoreCase("hard");
    }

    /** True when two of the four options are the same text, ignoring case. */
    public static boolean hasDuplicateOptions(String[] options) {
        if (options == null) {
            return false;
        }
        for (int i = 0; i < options.length; i++) {
            if (options[i] == null) {
                continue;
            }
            for (int j = i + 1; j < options.length; j++) {
                if (options[j] != null
                        && options[i].trim().equalsIgnoreCase(options[j].trim())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * True when another question in the bank already has this text
     * (ignoring case and surrounding spaces). Pass the index being
     * edited as {@code excludeIndex} so keeping the same text while
     * editing is not treated as a duplicate; pass -1 when adding.
     */
    public static boolean isDuplicateQuestion(List<Question> bank, String text,
                                              int excludeIndex) {
        if (bank == null || text == null || text.isBlank()) {
            return false;
        }
        String wanted = text.trim();
        for (int i = 0; i < bank.size(); i++) {
            if (i != excludeIndex
                    && bank.get(i).getText().equalsIgnoreCase(wanted)) {
                return true;
            }
        }
        return false;
    }

    /** True only for an explicit yes: "y" or "yes" in any casing. */
    public static boolean isYes(String input) {
        return input != null
                && (input.trim().equalsIgnoreCase("y")
                        || input.trim().equalsIgnoreCase("yes"));
    }
}
