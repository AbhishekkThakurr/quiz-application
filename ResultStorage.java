import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Saves and loads quiz results (the history behind the leaderboard).
 *
 * Day 5: one row per finished quiz in results.csv:
 *   player,playedAt,mode,category,difficulty,score,totalQuestions,totalTimeMillis,timeouts
 *
 * playedAt is ISO local date-time (2026-12-15T19:36:00). New attempts are
 * appended to the file instead of rewriting it, so the history only ever
 * grows. Loading reuses QuestionStorage's CSV parser, and rows that do
 * not parse into a valid QuizAttempt are skipped with a count, never fatal.
 */
public class ResultStorage {
    public static final String DEFAULT_FILE = "results.csv";
    private static final String HEADER =
            "player,playedAt,mode,category,difficulty,score,totalQuestions,totalTimeMillis,timeouts";
    private static final int FIELD_COUNT = 9;
    private static final DateTimeFormatter STORED_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private ResultStorage() {
        // Utility class — no instances.
    }

    /** Result of a load: the attempts that parsed, plus how many rows were skipped. */
    public record LoadResult(List<QuizAttempt> attempts, int skippedRows) {
    }

    /**
     * Leaderboard order: higher percentage first, then more correct
     * answers, then a faster finish, then the earlier attempt — so a
     * perfect score in less time always outranks a slower one.
     */
    public static final Comparator<QuizAttempt> LEADERBOARD_ORDER =
            Comparator.comparingDouble(QuizAttempt::getPercent).reversed()
                    .thenComparing(Comparator.comparingInt(QuizAttempt::getScore).reversed())
                    .thenComparingLong(QuizAttempt::getTotalTimeMillis)
                    .thenComparing(QuizAttempt::getPlayedAt);

    /** Appends one attempt, creating the file (with its header) if needed. */
    public static void append(QuizAttempt attempt, Path file) throws IOException {
        String row = toCsvRow(attempt) + "\n";
        if (!Files.exists(file) || Files.size(file) == 0) {
            Files.writeString(file, HEADER + "\n" + row, StandardCharsets.UTF_8);
            return;
        }
        String existing = Files.readString(file, StandardCharsets.UTF_8);
        String separator = existing.endsWith("\n") || existing.endsWith("\r") ? "" : "\n";
        Files.writeString(file, separator + row, StandardCharsets.UTF_8,
                StandardOpenOption.APPEND);
    }

    /** Writes the whole history to the file, replacing whatever was there. */
    public static void save(List<QuizAttempt> attempts, Path file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER).append('\n');
        for (QuizAttempt attempt : attempts) {
            sb.append(toCsvRow(attempt)).append('\n');
        }
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }

    /** Loads the history in file order (oldest first); bad rows are skipped. */
    public static LoadResult load(Path file) throws IOException {
        String content = Files.readString(file, StandardCharsets.UTF_8);
        List<List<String>> rows = QuestionStorage.parseCsv(content);
        List<QuizAttempt> attempts = new ArrayList<>();
        int skipped = 0;
        for (List<String> row : rows) {
            if (QuestionStorage.isBlankRow(row) || isHeader(row)) {
                continue;
            }
            QuizAttempt attempt = toAttempt(row);
            if (attempt == null) {
                skipped++;
            } else {
                attempts.add(attempt);
            }
        }
        return new LoadResult(attempts, skipped);
    }

    /** The best {@code limit} attempts in leaderboard order (a copy; input untouched). */
    public static List<QuizAttempt> leaderboard(List<QuizAttempt> attempts, int limit) {
        List<QuizAttempt> sorted = new ArrayList<>(attempts);
        sorted.sort(LEADERBOARD_ORDER);
        return limit >= 0 && sorted.size() > limit
                ? new ArrayList<>(sorted.subList(0, limit)) : sorted;
    }

    /** 1-based leaderboard rank of an attempt within the history, or -1 if absent. */
    public static int rankOf(List<QuizAttempt> attempts, QuizAttempt attempt) {
        List<QuizAttempt> sorted = leaderboard(attempts, -1);
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i) == attempt) {
                return i + 1;
            }
        }
        return -1;
    }

    private static String toCsvRow(QuizAttempt a) {
        return String.join(",",
                QuestionStorage.csvField(a.getPlayerName()),
                a.getPlayedAt().format(STORED_TIME),
                QuestionStorage.csvField(a.getMode()),
                QuestionStorage.csvField(a.getCategory()),
                QuestionStorage.csvField(a.getDifficulty()),
                Integer.toString(a.getScore()),
                Integer.toString(a.getTotalQuestions()),
                Long.toString(a.getTotalTimeMillis()),
                Integer.toString(a.getTimeouts()));
    }

    private static QuizAttempt toAttempt(List<String> row) {
        if (row.size() != FIELD_COUNT) {
            return null;
        }
        try {
            return new QuizAttempt(
                    row.get(0),
                    LocalDateTime.parse(row.get(1).trim(), STORED_TIME),
                    row.get(2),
                    row.get(3),
                    row.get(4),
                    Integer.parseInt(row.get(5).trim()),
                    Integer.parseInt(row.get(6).trim()),
                    Long.parseLong(row.get(7).trim()),
                    Integer.parseInt(row.get(8).trim()));
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return null;
        }
    }

    private static boolean isHeader(List<String> row) {
        return row.size() == FIELD_COUNT
                && row.get(0).trim().equalsIgnoreCase("player")
                && row.get(1).trim().equalsIgnoreCase("playedAt");
    }
}
