/**
 * One multiple-choice question in the quiz bank.
 *
 * A question has its text, exactly four options (A, B, C, D),
 * the letter of the correct option, a category (for example "Java")
 * and a difficulty ("Easy", "Medium" or "Hard").
 */
public class Question {
    private final String text;
    private final String[] options; // always length 4, index 0 = A ... 3 = D
    private final char correctOption; // 'A', 'B', 'C' or 'D'
    private final String category;
    private final String difficulty;

    public Question(String text, String[] options, char correctOption,
                    String category, String difficulty) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Question text cannot be blank.");
        }
        if (options == null || options.length != 4) {
            throw new IllegalArgumentException("A question needs exactly 4 options.");
        }
        for (String option : options) {
            if (option == null || option.isBlank()) {
                throw new IllegalArgumentException("Options cannot be blank.");
            }
        }
        if (InputValidator.hasDuplicateOptions(options)) {
            throw new IllegalArgumentException(
                    "Options must all be different — two options have the same text.");
        }
        if (difficulty != null && !difficulty.isBlank()
                && !InputValidator.isValidDifficulty(difficulty)) {
            throw new IllegalArgumentException(
                    "Difficulty must be Easy, Medium or Hard.");
        }
        correctOption = Character.toUpperCase(correctOption);
        if (correctOption < 'A' || correctOption > 'D') {
            throw new IllegalArgumentException("Correct option must be A, B, C or D.");
        }
        this.text = text.trim();
        this.options = new String[4];
        for (int i = 0; i < 4; i++) {
            this.options[i] = options[i].trim();
        }
        this.correctOption = correctOption;
        this.category = (category == null || category.isBlank()) ? "General" : category.trim();
        this.difficulty = normalizeDifficulty(difficulty);
    }

    public String getText() {
        return text;
    }

    public String[] getOptions() {
        return options.clone();
    }

    public String getOption(char letter) {
        return options[Character.toUpperCase(letter) - 'A'];
    }

    public char getCorrectOption() {
        return correctOption;
    }

    public String getCategory() {
        return category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    /** Normalises Easy/Medium/Hard casing so filters match reliably. */
    private static String normalizeDifficulty(String difficulty) {
        if (difficulty == null || difficulty.isBlank()) {
            return "Easy";
        }
        String value = difficulty.trim();
        if (value.equalsIgnoreCase("easy")) return "Easy";
        if (value.equalsIgnoreCase("medium")) return "Medium";
        if (value.equalsIgnoreCase("hard")) return "Hard";
        return value;
    }

    /** True when this question belongs to the given category (blank/"All" matches everything). */
    public boolean matchesCategory(String wanted) {
        return wanted == null || wanted.isBlank() || wanted.trim().equalsIgnoreCase("All")
                || category.equalsIgnoreCase(wanted.trim());
    }

    /** True when this question has the given difficulty (blank/"All" matches everything). */
    public boolean matchesDifficulty(String wanted) {
        return wanted == null || wanted.isBlank() || wanted.trim().equalsIgnoreCase("All")
                || difficulty.equalsIgnoreCase(wanted.trim());
    }

    /** True when the given answer letter matches the correct option. */
    public boolean isCorrect(char answer) {
        return Character.toUpperCase(answer) == correctOption;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(category).append(" | ").append(difficulty).append("] ")
          .append(text).append("\n");
        char letter = 'A';
        for (String option : options) {
            sb.append("  ").append(letter).append(". ").append(option).append("\n");
            letter++;
        }
        sb.append("  Correct answer: ").append(correctOption);
        return sb.toString();
    }
}
