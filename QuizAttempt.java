import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One finished quiz run, kept for the results history and leaderboard.
 *
 * Day 5: every completed quiz becomes a QuizAttempt — who played, when,
 * which filter and mode they chose, and how they scored — so it can be
 * saved to results.csv and ranked against earlier attempts.
 */
public class QuizAttempt {
    public static final String DEFAULT_PLAYER = "Guest";
    private static final DateTimeFormatter DISPLAY_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String playerName;
    private final LocalDateTime playedAt;
    private final String mode;
    private final String category;
    private final String difficulty;
    private final int score;
    private final int totalQuestions;
    private final long totalTimeMillis;
    private final int timeouts;

    public QuizAttempt(String playerName, LocalDateTime playedAt, String mode,
                       String category, String difficulty, int score,
                       int totalQuestions, long totalTimeMillis, int timeouts) {
        if (playedAt == null) {
            throw new IllegalArgumentException("playedAt cannot be null");
        }
        if (totalQuestions <= 0) {
            throw new IllegalArgumentException("totalQuestions must be at least 1");
        }
        if (score < 0 || score > totalQuestions) {
            throw new IllegalArgumentException("score must be between 0 and totalQuestions");
        }
        if (totalTimeMillis < 0) {
            throw new IllegalArgumentException("totalTimeMillis cannot be negative");
        }
        if (timeouts < 0 || timeouts > totalQuestions) {
            throw new IllegalArgumentException("timeouts must be between 0 and totalQuestions");
        }
        this.playerName = clean(playerName, DEFAULT_PLAYER);
        this.playedAt = playedAt;
        this.mode = clean(mode, QuizMode.PRACTICE.getLabel());
        this.category = clean(category, "All");
        this.difficulty = clean(difficulty, "All");
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.totalTimeMillis = totalTimeMillis;
        this.timeouts = timeouts;
    }

    private static String clean(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    public String getPlayerName() {
        return playerName;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }

    public String getMode() {
        return mode;
    }

    public String getCategory() {
        return category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public long getTotalTimeMillis() {
        return totalTimeMillis;
    }

    public int getTimeouts() {
        return timeouts;
    }

    /** Score as a percentage, 0–100. */
    public double getPercent() {
        return 100.0 * score / totalQuestions;
    }

    public String getGrade() {
        return gradeFor(getPercent());
    }

    /** Same grade bands the result screen has always used. */
    public static String gradeFor(double percent) {
        if (percent >= 90) return "Excellent!";
        if (percent >= 70) return "Good job!";
        if (percent >= 50) return "Fair — keep practising.";
        return "Needs more practice.";
    }

    /** "2026-12-15 19:36" — short form for history and leaderboard rows. */
    public String displayTime() {
        return playedAt.format(DISPLAY_TIME);
    }

    /** One-line summary, e.g. for the history list. */
    public String summaryLine() {
        return displayTime() + " | " + playerName + " | " + mode + " | "
                + category + " | " + difficulty + " | "
                + score + "/" + totalQuestions
                + " (" + String.format("%.0f", getPercent()) + "%) | "
                + QuizTimer.formatDuration(totalTimeMillis)
                + (timeouts > 0 ? " | " + timeouts + " time out"
                        + (timeouts == 1 ? "" : "s") : "");
    }
}
