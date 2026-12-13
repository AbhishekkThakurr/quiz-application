/**
 * How a quiz run behaves.
 *
 * Day 3: PRACTICE gives instant feedback after every answer and has
 * no time pressure, so it is for learning. TIMED applies a
 * per-question time limit, hides feedback until the end, and then
 * shows a review — so it feels like a real test.
 */
public enum QuizMode {
    PRACTICE("Practice", "instant feedback after every answer, no time limit"),
    TIMED("Timed", "per-question time limit, feedback only in the end review");

    private final String label;
    private final String description;

    QuizMode(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public boolean isTimed() {
        return this == TIMED;
    }

    public boolean showsInstantFeedback() {
        return this == PRACTICE;
    }

    /**
     * Parses the menu answer for the mode. Blank input and "1" mean
     * Practice (the safe default), "2" means Timed; the words
     * "practice" and "timed" are also accepted, ignoring case.
     * Returns null for anything else so the caller can ask again.
     */
    public static QuizMode fromInput(String input) {
        if (input == null) {
            return PRACTICE;
        }
        String value = input.trim().toLowerCase();
        return switch (value) {
            case "", "1", "p", "practice" -> PRACTICE;
            case "2", "t", "timed", "timer" -> TIMED;
            default -> null;
        };
    }
}
