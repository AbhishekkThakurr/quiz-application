import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Quiz Application — a console-based multiple-choice quiz app.
 *
 * Day 1: add questions to the bank, list them, and take a quiz
 * (one answer each, score and grade at the end).
 * Day 2: browse or play by category and difficulty filter, and
 * shuffle the questions before a quiz. The bank starts with sample
 * Java, Python and DSA questions so every filter has something in it.
 * Day 3: choose Practice mode (instant feedback, no clock) or Timed
 * mode (per-question time limit, feedback deferred to an end review
 * with per-question and total times).
 * Day 4: the question bank is saved to and loaded from questions.csv —
 * loaded on startup when the file exists (sample questions otherwise),
 * auto-saved after every added question, with manual save/load in the menu.
 */
public class QuizApp {
    private static final List<Question> bank = new ArrayList<>();
    private static final Path BANK_FILE = Path.of(QuestionStorage.DEFAULT_FILE);

    public static void main(String[] args) {
        System.out.println("===== Quiz Application =====");
        loadBankOnStartup();
        Scanner scanner = new Scanner(System.in);
        try {
            while (true) {
                System.out.println();
                System.out.println("Questions in bank: " + bank.size());
                System.out.println("1. Add a question");
                System.out.println("2. List all questions");
                System.out.println("3. List by category / difficulty");
                System.out.println("4. Take a quiz");
                System.out.println("5. Save question bank to " + QuestionStorage.DEFAULT_FILE);
                System.out.println("6. Load question bank from " + QuestionStorage.DEFAULT_FILE);
                System.out.println("7. Exit");
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> addQuestion(scanner);
                    case "2" -> listQuestions();
                    case "3" -> listFiltered(scanner);
                    case "4" -> takeQuiz(scanner);
                    case "5" -> saveBank();
                    case "6" -> loadBank();
                    case "7", "0", "exit", "quit" -> {
                        System.out.println("Thanks for playing. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option. Please choose 1-7.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput ended. Goodbye!");
        } finally {
            scanner.close();
        }
    }

    /** Starter questions across categories/difficulties so filters work on first run. */
    private static void seedSampleQuestions() {
        bank.add(new Question(
                "Which keyword is used to create an object in Java?",
                new String[]{"class", "new", "this", "void"}, 'B', "Java", "Easy"));
        bank.add(new Question(
                "What is the size of an int in Java?",
                new String[]{"2 bytes", "4 bytes", "8 bytes", "Depends on the platform"}, 'B', "Java", "Easy"));
        bank.add(new Question(
                "Which of these is NOT a Java access modifier?",
                new String[]{"public", "private", "protected", "friend"}, 'D', "Java", "Medium"));
        bank.add(new Question(
                "Which Java collection does NOT allow duplicate elements?",
                new String[]{"ArrayList", "HashSet", "LinkedList", "Vector"}, 'B', "Java", "Hard"));
        bank.add(new Question(
                "Which symbol starts a single-line comment in Python?",
                new String[]{"//", "#", "/*", "--"}, 'B', "Python", "Easy"));
        bank.add(new Question(
                "What does len([10, 20, 30]) return in Python?",
                new String[]{"2", "3", "30", "60"}, 'B', "Python", "Medium"));
        bank.add(new Question(
                "Which data structure follows Last In, First Out (LIFO)?",
                new String[]{"Queue", "Stack", "Array", "Graph"}, 'B', "DSA", "Easy"));
        bank.add(new Question(
                "What is the time complexity of binary search on a sorted array?",
                new String[]{"O(n)", "O(n log n)", "O(log n)", "O(1)"}, 'C', "DSA", "Hard"));
    }

    private static void addQuestion(Scanner scanner) {
        System.out.println("\n-- Add a question --");
        System.out.print("Question text: ");
        String text = scanner.nextLine().trim();
        if (text.isBlank()) {
            System.out.println("Question text cannot be blank.");
            return;
        }
        String[] options = new String[4];
        char letter = 'A';
        for (int i = 0; i < 4; i++) {
            System.out.print("Option " + letter + ": ");
            options[i] = scanner.nextLine().trim();
            if (options[i].isBlank()) {
                System.out.println("Options cannot be blank.");
                return;
            }
            letter++;
        }
        System.out.print("Correct option (A/B/C/D): ");
        String answer = scanner.nextLine().trim().toUpperCase();
        if (answer.length() != 1 || answer.charAt(0) < 'A' || answer.charAt(0) > 'D') {
            System.out.println("Correct option must be A, B, C or D.");
            return;
        }
        System.out.print("Category (press Enter for General): ");
        String category = scanner.nextLine().trim();
        System.out.print("Difficulty — Easy / Medium / Hard (press Enter for Easy): ");
        String difficulty = scanner.nextLine().trim();
        try {
            bank.add(new Question(text, options, answer.charAt(0), category, difficulty));
            System.out.println("Question added. Bank now has " + bank.size() + " questions.");
            saveBankQuietly();
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add question: " + e.getMessage());
        }
    }


    /**
     * On startup, load questions.csv when it exists and holds at least one
     * valid question; otherwise start from the sample questions so the app
     * is playable on first run.
     */
    private static void loadBankOnStartup() {
        if (Files.exists(BANK_FILE)) {
            try {
                QuestionStorage.LoadResult result = QuestionStorage.load(BANK_FILE);
                if (!result.questions().isEmpty()) {
                    bank.addAll(result.questions());
                    System.out.println("Loaded " + bank.size() + " questions from "
                            + QuestionStorage.DEFAULT_FILE
                            + skippedNote(result.skippedRows()) + ".");
                    return;
                }
                System.out.println(QuestionStorage.DEFAULT_FILE
                        + " has no valid questions, so the sample questions were loaded instead.");
            } catch (IOException e) {
                System.out.println("Could not read " + QuestionStorage.DEFAULT_FILE
                        + " (" + e.getMessage() + "), so the sample questions were loaded instead.");
            }
        } else {
            System.out.println("No " + QuestionStorage.DEFAULT_FILE
                    + " found, so the sample questions were loaded. "
                    + "Use option 5 to save the bank to a file.");
        }
        seedSampleQuestions();
    }

    /** Menu option 5: save the whole bank, reporting success or the failure. */
    private static void saveBank() {
        try {
            QuestionStorage.save(bank, BANK_FILE);
            System.out.println("Saved " + bank.size() + " questions to "
                    + QuestionStorage.DEFAULT_FILE + ".");
        } catch (IOException e) {
            System.out.println("Could not save to " + QuestionStorage.DEFAULT_FILE
                    + ": " + e.getMessage());
        }
    }

    /** Auto-save after adding a question; a failure only warns, the question stays in memory. */
    private static void saveBankQuietly() {
        try {
            QuestionStorage.save(bank, BANK_FILE);
            System.out.println("Bank saved to " + QuestionStorage.DEFAULT_FILE + ".");
        } catch (IOException e) {
            System.out.println("Warning: question kept in memory, but saving to "
                    + QuestionStorage.DEFAULT_FILE + " failed: " + e.getMessage());
        }
    }

    /**
     * Menu option 6: reload the bank from the file. The current bank is
     * only replaced when the file yields at least one valid question, so a
     * broken or empty file can never wipe out the questions in memory.
     */
    private static void loadBank() {
        if (!Files.exists(BANK_FILE)) {
            System.out.println("No " + QuestionStorage.DEFAULT_FILE
                    + " found. Save the bank first with option 5.");
            return;
        }
        try {
            QuestionStorage.LoadResult result = QuestionStorage.load(BANK_FILE);
            if (result.questions().isEmpty()) {
                System.out.println("No valid questions in " + QuestionStorage.DEFAULT_FILE
                        + skippedNote(result.skippedRows())
                        + ". The current bank was kept unchanged.");
                return;
            }
            bank.clear();
            bank.addAll(result.questions());
            System.out.println("Loaded " + bank.size() + " questions from "
                    + QuestionStorage.DEFAULT_FILE
                    + skippedNote(result.skippedRows()) + ".");
        } catch (IOException e) {
            System.out.println("Could not load from " + QuestionStorage.DEFAULT_FILE
                    + ": " + e.getMessage() + ". The current bank was kept unchanged.");
        }
    }

    private static String skippedNote(int skippedRows) {
        return skippedRows == 0 ? "" : " (" + skippedRows + " invalid row"
                + (skippedRows == 1 ? "" : "s") + " skipped)";
    }

    private static void listQuestions() {
        System.out.println("\n-- Question bank (" + bank.size() + " questions) --");
        if (bank.isEmpty()) {
            System.out.println("No questions yet. Add one from option 1.");
            return;
        }
        int number = 1;
        for (Question q : bank) {
            System.out.println("\nQ" + number + ". " + q);
            number++;
        }
    }


    /** Asks for a category and difficulty; blank input means "All". Returns {category, difficulty}. */
    private static String[] askFilters(Scanner scanner) {
        System.out.println("Categories: All, " + String.join(", ", QuizFilter.categories(bank)));
        System.out.print("Category (press Enter for All): ");
        String category = scanner.nextLine().trim();
        System.out.println("Difficulties: All, " + String.join(", ", QuizFilter.difficulties(bank)));
        System.out.print("Difficulty (press Enter for All): ");
        String difficulty = scanner.nextLine().trim();
        return new String[]{category, difficulty};
    }

    private static String filterLabel(String category, String difficulty) {
        String c = category.isBlank() ? "All categories" : category;
        String d = difficulty.isBlank() ? "All difficulties" : difficulty;
        return c + " | " + d;
    }

    private static void listFiltered(Scanner scanner) {
        if (bank.isEmpty()) {
            System.out.println("No questions yet. Add one from option 1.");
            return;
        }
        System.out.println("\n-- List by category / difficulty --");
        String[] filters = askFilters(scanner);
        List<Question> matches = QuizFilter.filter(bank, filters[0], filters[1]);
        System.out.println("\n-- " + filterLabel(filters[0], filters[1])
                + " (" + matches.size() + " of " + bank.size() + " questions) --");
        if (matches.isEmpty()) {
            System.out.println("No questions match that filter. Check the spelling, or press Enter for All.");
            return;
        }
        int number = 1;
        for (Question q : matches) {
            System.out.println("\nQ" + number + ". " + q);
            number++;
        }
    }

    private static void takeQuiz(Scanner scanner) {
        if (bank.isEmpty()) {
            System.out.println("No questions in the bank yet. Add some first.");
            return;
        }
        System.out.println("\n-- Take a quiz --");
        String[] filters = askFilters(scanner);
        List<Question> questions = QuizFilter.filter(bank, filters[0], filters[1]);
        if (questions.isEmpty()) {
            System.out.println("No questions match that filter, so there is no quiz to take.");
            return;
        }
        System.out.print("Shuffle questions? (Y/n, Enter for yes): ");
        String shuffleAnswer = scanner.nextLine().trim();
        boolean shuffle = !shuffleAnswer.equalsIgnoreCase("n") && !shuffleAnswer.equalsIgnoreCase("no");
        if (shuffle) {
            questions = QuizFilter.shuffled(questions);
        }
        QuizMode mode = askMode(scanner);
        int secondsPerQuestion = mode.isTimed() ? askSecondsPerQuestion(scanner) : 0;

        System.out.println("\n-- Quiz: " + questions.size() + " questions ("
                + filterLabel(filters[0], filters[1]) + (shuffle ? ", shuffled" : ", in bank order")
                + ", " + mode.getLabel() + " mode"
                + (mode.isTimed() ? ", " + secondsPerQuestion + "s per question" : "") + ") --");
        System.out.println("Type A, B, C or D for each question. Good luck!");
        if (mode.isTimed()) {
            System.out.println("Answers after the time limit count as time outs. "
                    + "Feedback comes in the review at the end.");
        }

        List<QuestionResult> results = new ArrayList<>();
        long quizStart = QuizTimer.start();
        int number = 1;
        for (Question q : questions) {
            System.out.println("\nQ" + number + ". " + q.getText());
            char letter = 'A';
            for (String option : q.getOptions()) {
                System.out.println("  " + letter + ". " + option);
                letter++;
            }
            if (mode.isTimed()) {
                System.out.println("  (time limit: " + secondsPerQuestion + "s)");
            }
            System.out.print("Your answer: ");
            long questionStart = QuizTimer.start();
            String answer = scanner.nextLine().trim().toUpperCase();
            long timeMillis = QuizTimer.elapsedMillis(questionStart);
            boolean timedOut = mode.isTimed() && QuizTimer.isTimedOut(timeMillis, secondsPerQuestion);
            char given = answer.length() == 1 ? answer.charAt(0) : '\0';
            QuestionResult result = new QuestionResult(q, given, timeMillis, timedOut);
            results.add(result);
            if (mode.showsInstantFeedback()) {
                if (result.isCorrect()) {
                    System.out.println("Correct! (" + QuizTimer.formatSeconds(timeMillis) + ")");
                } else if (result.getGivenAnswer() != '\0') {
                    System.out.println("Wrong. Correct answer: " + q.getCorrectOption()
                            + ". " + q.getOption(q.getCorrectOption())
                            + " (" + QuizTimer.formatSeconds(timeMillis) + ")");
                } else {
                    System.out.println("Not a valid option — counted as wrong. Correct answer: "
                            + q.getCorrectOption() + ". " + q.getOption(q.getCorrectOption())
                            + " (" + QuizTimer.formatSeconds(timeMillis) + ")");
                }
            } else if (timedOut) {
                System.out.println("Time out! That took " + QuizTimer.formatSeconds(timeMillis)
                        + " (limit " + secondsPerQuestion + "s).");
            }
            number++;
        }
        long totalMillis = QuizTimer.elapsedMillis(quizStart);
        showResult(results, mode, totalMillis);
    }

    /** Asks Practice vs Timed; blank input means Practice, invalid input is re-asked. */
    private static QuizMode askMode(Scanner scanner) {
        while (true) {
            System.out.println("Mode: 1. " + QuizMode.PRACTICE.getLabel()
                    + " (" + QuizMode.PRACTICE.getDescription() + ")");
            System.out.println("      2. " + QuizMode.TIMED.getLabel()
                    + " (" + QuizMode.TIMED.getDescription() + ")");
            System.out.print("Choose mode (Enter for Practice): ");
            QuizMode mode = QuizMode.fromInput(scanner.nextLine());
            if (mode != null) {
                return mode;
            }
            System.out.println("Please enter 1 for Practice or 2 for Timed.");
        }
    }

    /** Asks the per-question limit for timed mode; blank means the default. */
    private static int askSecondsPerQuestion(Scanner scanner) {
        while (true) {
            System.out.print("Seconds per question (Enter for "
                    + QuizTimer.DEFAULT_SECONDS_PER_QUESTION + ", "
                    + QuizTimer.MIN_SECONDS_PER_QUESTION + "-"
                    + QuizTimer.MAX_SECONDS_PER_QUESTION + "): ");
            String input = scanner.nextLine().trim();
            if (input.isBlank()) {
                return QuizTimer.DEFAULT_SECONDS_PER_QUESTION;
            }
            try {
                int seconds = Integer.parseInt(input);
                if (QuizTimer.isValidLimit(seconds)) {
                    return seconds;
                }
            } catch (NumberFormatException ignored) {
                // Fall through to the re-ask message below.
            }
            System.out.println("Please enter a whole number between "
                    + QuizTimer.MIN_SECONDS_PER_QUESTION + " and "
                    + QuizTimer.MAX_SECONDS_PER_QUESTION + ".");
        }
    }

    /** Score, grade, timing summary, and (in timed mode) the full review. */
    private static void showResult(List<QuestionResult> results, QuizMode mode, long totalMillis) {
        int score = 0;
        int timeouts = 0;
        for (QuestionResult result : results) {
            if (result.isCorrect()) {
                score++;
            }
            if (result.isTimedOut()) {
                timeouts++;
            }
        }
        double percent = results.isEmpty() ? 0 : 100.0 * score / results.size();
        System.out.println("\n===== Result (" + mode.getLabel() + " mode) =====");
        System.out.println("Score: " + score + " / " + results.size()
                + " (" + String.format("%.0f", percent) + "%)");
        System.out.println("Grade: " + gradeFor(percent));
        System.out.println("Total time: " + QuizTimer.formatDuration(totalMillis)
                + " (average " + QuizTimer.formatSeconds(
                        QuizTimer.averageMillis(totalMillis, results.size())) + " per question)");
        if (mode.isTimed()) {
            System.out.println("Time outs: " + timeouts);
            System.out.println("\n-- Review --");
            int number = 1;
            for (QuestionResult result : results) {
                System.out.println(result.reviewLine(number));
                number++;
            }
        }
    }

    private static String gradeFor(double percent) {
        if (percent >= 90) return "Excellent!";
        if (percent >= 70) return "Good job!";
        if (percent >= 50) return "Fair — keep practising.";
        return "Needs more practice.";
    }
}
