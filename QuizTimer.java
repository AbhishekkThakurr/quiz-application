/**
 * Timing helpers for the timed quiz mode.
 *
 * Day 3: measure how long each answer takes with System.nanoTime()
 * (a monotonic clock, so wall-clock changes cannot skew it), decide
 * whether an answer beat the per-question limit, and format
 * durations for the result screen.
 */
public final class QuizTimer {

    /** Default per-question limit offered in timed mode, in seconds. */
    public static final int DEFAULT_SECONDS_PER_QUESTION = 30;
    public static final int MIN_SECONDS_PER_QUESTION = 1;
    public static final int MAX_SECONDS_PER_QUESTION = 300;

    private QuizTimer() {
        // Utility class — no instances.
    }

    /** Start stamp for one question; pass it to elapsedMillis later. */
    public static long start() {
        return System.nanoTime();
    }

    /** Milliseconds between a start() stamp and now. */
    public static long elapsedMillis(long startNanos) {
        return Math.max(0, (System.nanoTime() - startNanos) / 1_000_000);
    }

    /**
     * True when the answer took longer than the limit. A limit of
     * zero or less means "no limit", so it never times out. An
     * answer landing exactly on the limit still counts as in time.
     */
    public static boolean isTimedOut(long elapsedMillis, int limitSeconds) {
        return limitSeconds > 0 && elapsedMillis > limitSeconds * 1000L;
    }

    /** True when the requested per-question limit is acceptable. */
    public static boolean isValidLimit(int seconds) {
        return seconds >= MIN_SECONDS_PER_QUESTION && seconds <= MAX_SECONDS_PER_QUESTION;
    }

    /** "0.4s", "12.0s" — one decimal place, for a single answer. */
    public static String formatSeconds(long millis) {
        return String.format("%.1fs", millis / 1000.0);
    }

    /** "45s" under a minute, otherwise "2m 05s", for a whole quiz. */
    public static String formatDuration(long millis) {
        long totalSeconds = Math.round(millis / 1000.0);
        if (totalSeconds < 60) {
            return totalSeconds + "s";
        }
        return (totalSeconds / 60) + "m " + String.format("%02ds", totalSeconds % 60);
    }

    /** Average milliseconds per question; 0 when there were none. */
    public static long averageMillis(long totalMillis, int questionCount) {
        return questionCount <= 0 ? 0 : totalMillis / questionCount;
    }
}
