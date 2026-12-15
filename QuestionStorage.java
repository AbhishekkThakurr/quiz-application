import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads the question bank as a CSV file.
 *
 * One row per question:
 *   text,optionA,optionB,optionC,optionD,correctOption,category,difficulty
 *
 * Fields that contain a comma, a quote or a line break are wrapped in
 * double quotes, and a quote inside a field is doubled ("") — the usual
 * CSV rules, so a question like "Last In, First Out (LIFO)?" survives
 * the round trip. The loader reads the whole file character by character
 * for the same reason, and skips rows it cannot turn into a valid
 * Question instead of failing the whole load. The CSV quoting/parsing
 * helpers are package-private so ResultStorage (Day 5) reuses them
 * instead of keeping a second copy of the CSV rules.
 */
public class QuestionStorage {
    public static final String DEFAULT_FILE = "questions.csv";
    private static final String HEADER =
            "text,optionA,optionB,optionC,optionD,correctOption,category,difficulty";
    private static final int FIELD_COUNT = 8;

    private QuestionStorage() {
        // Utility class — no instances.
    }

    /** Result of a load: the questions that parsed, plus how many rows were skipped. */
    public record LoadResult(List<Question> questions, int skippedRows) {
    }

    /** Writes the whole bank to the file, replacing whatever was there. */
    public static void save(List<Question> bank, Path file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER).append('\n');
        for (Question q : bank) {
            String[] options = q.getOptions();
            sb.append(csvField(q.getText())).append(',')
              .append(csvField(options[0])).append(',')
              .append(csvField(options[1])).append(',')
              .append(csvField(options[2])).append(',')
              .append(csvField(options[3])).append(',')
              .append(q.getCorrectOption()).append(',')
              .append(csvField(q.getCategory())).append(',')
              .append(csvField(q.getDifficulty()))
              .append('\n');
        }
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }

    /**
     * Loads questions from the file. The header row is skipped when present.
     * Rows with the wrong number of fields, a bad correct-option letter or
     * blank text/options are counted as skipped, not treated as fatal.
     */
    public static LoadResult load(Path file) throws IOException {
        String content = Files.readString(file, StandardCharsets.UTF_8);
        List<List<String>> rows = parseCsv(content);
        List<Question> questions = new ArrayList<>();
        int skipped = 0;
        for (List<String> row : rows) {
            if (isBlankRow(row) || isHeader(row)) {
                continue;
            }
            Question question = toQuestion(row);
            if (question == null) {
                skipped++;
            } else {
                questions.add(question);
            }
        }
        return new LoadResult(questions, skipped);
    }

    private static Question toQuestion(List<String> row) {
        if (row.size() != FIELD_COUNT) {
            return null;
        }
        String answer = row.get(5).trim().toUpperCase();
        if (answer.length() != 1) {
            return null;
        }
        try {
            return new Question(
                    row.get(0),
                    new String[]{row.get(1), row.get(2), row.get(3), row.get(4)},
                    answer.charAt(0),
                    row.get(6),
                    row.get(7));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    static boolean isBlankRow(List<String> row) {
        return row.size() == 1 && row.get(0).isBlank();
    }

    private static boolean isHeader(List<String> row) {
        return row.size() == FIELD_COUNT
                && row.get(0).trim().equalsIgnoreCase("text")
                && row.get(5).trim().equalsIgnoreCase("correctOption");
    }

    /** Quotes a field when it contains a comma, quote or line break. */
    static String csvField(String value) {
        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {
            return '"' + value.replace("\"", "\"\"") + '"';
        }
        return value;
    }

    /** Splits CSV text into rows of fields, honouring quoted fields. */
    static List<List<String>> parseCsv(String content) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                        field.append('"');
                        i++; // skip the second quote of the "" pair
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(c);
                }
            } else if (c == '"' && field.length() == 0) {
                inQuotes = true;
            } else if (c == ',') {
                row.add(field.toString());
                field.setLength(0);
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') {
                    i++; // treat CRLF as one line break
                }
                row.add(field.toString());
                field.setLength(0);
                rows.add(row);
                row = new ArrayList<>();
            } else {
                field.append(c);
            }
        }
        if (field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            rows.add(row);
        }
        return rows;
    }
}
