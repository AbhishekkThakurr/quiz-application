/**
 * The outcome of answering one question in a quiz run.
 *
 * Day 3: timed mode hides feedback while the quiz is running, so
 * every answer is stored here and shown in the end review. The
 * same record carries how long the answer took and whether it
 * beat the per-question time limit.
 */
public class QuestionResult {
    private final Question question;
    private final char givenAnswer; // 'A'-'D', or '\0' when nothing valid was typed
    private final long timeMillis;
    private final boolean timedOut;

    public QuestionResult(Question question, char givenAnswer, long timeMillis, boolean timedOut) {
        this.question = question;
        char upper = Character.toUpperCase(givenAnswer);
        this.givenAnswer = (upper >= 'A' && upper <= 'D') ? upper : '\0';
        this.timeMillis = Math.max(0, timeMillis);
        this.timedOut = timedOut;
    }

    public Question getQuestion() {
        return question;
    }

    /** The letter typed, or '\0' if the input was not A-D. */
    public char getGivenAnswer() {
        return givenAnswer;
    }

    public long getTimeMillis() {
        return timeMillis;
    }

    public boolean isTimedOut() {
        return timedOut;
    }

    /**
     * Counts towards the score only when the right letter was given
     * in time — a correct answer after the limit is still a timeout.
     */
    public boolean isCorrect() {
        return !timedOut && givenAnswer != '\0' && question.isCorrect(givenAnswer);
    }

    /** One review line, e.g. "Q2. [Java | Easy] ... — you: B, correct: B (3.2s)". */
    public String reviewLine(int number) {
        String yours = givenAnswer == '\0' ? "(no valid answer)" : String.valueOf(givenAnswer);
        String verdict = timedOut ? "TIME OUT" : (isCorrect() ? "Correct" : "Wrong");
        return "Q" + number + ". [" + question.getCategory() + " | " + question.getDifficulty() + "] "
                + question.getText()
                + "\n     You: " + yours + " | Correct: " + question.getCorrectOption()
                + ". " + question.getOption(question.getCorrectOption())
                + " | " + verdict + " | " + QuizTimer.formatSeconds(timeMillis);
    }
}
