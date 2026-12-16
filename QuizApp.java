import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.time.LocalDateTime;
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
 * Day 5: every finished quiz is recorded under the player's name and
 * appended to results.csv; the menu shows the results history (most
 * recent first, with averages) and a top-10 leaderboard.
 * Day 6: edit and delete questions from the bank (Enter keeps the
 * current value while editing, delete asks for confirmation), stricter
 * validation (duplicate questions/options and unknown difficulties are
 * rejected), and a grouped menu.
 */
public class QuizApp {
    private static final List<Question> bank = new ArrayList<>();
    private static final List<QuizAttempt> history = new ArrayList<>();
    private static final Path BANK_FILE = Path.of(QuestionStorage.DEFAULT_FILE);
    private static final Path RESULTS_FILE = Path.of(ResultStorage.DEFAULT_FILE);

    public static void main(String[] args) {
        System.out.println("===== Quiz Application =====");
        loadBankOnStartup();
        loadHistoryOnStartup();
        Scanner scanner = new Scanner(System.in);
        try {
            while (true) {
                System.out.println();
                System.out.println("Questions in bank: " + bank.size()
                        + " | Results saved: " + history.size());
                System.out.println("-- Question bank --");
                System.out.println("1. Add a question");
                System.out.println("2. List all questions");
                System.out.println("3. List by category / difficulty");
                System.out.println("4. Edit a question");
                System.out.println("5. Delete a question");
                System.out.println("6. Save question bank to " + QuestionStorage.DEFAULT_FILE);
                System.out.println("7. Load question bank from " + QuestionStorage.DEFAULT_FILE);
                System.out.println("-- Quiz --");
                System.out.println("8. Take a quiz");
                System.out.println("-- Results --");
                System.out.println("9. Results history");
                System.out.println("10. Leaderboard (top 10)");
                System.out.println("11. Exit");
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> addQuestion(scanner);
                    case "2" -> listQuestions();
                    case "3" -> listFiltered(scanner);
                    case "4" -> editQuestion(scanner);
                    case "5" -> deleteQuestion(scanner);
                    case "6" -> saveBank();
                    case "7" -> loadBank();
                    case "8" -> takeQuiz(scanner);
                    case "9" -> showHistory();
                    case "10" -> showLeaderboard();
                    case "11", "0", "exit", "quit" -> {
                        System.out.println("Thanks for playing. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option. Please choose 1-11.");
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
        if (InputValidator.isDuplicateQuestion(bank, text, -1)) {
            System.out.println("That question is already in the bank. "
                    + "Use option 4 to edit it instead.");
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
        if (InputValidator.hasDuplicateOptions(options)) {
            System.out.println("Options must all be different — "
                    + "two options have the same text.");
            return;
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
        if (!difficulty.isBlank() && !InputValidator.isValidDifficulty(difficulty)) {
            System.out.println("Difficulty must be Easy, Medium or Hard.");
            return;
        }
        try {
            bank.add(new Question(text, options, answer.charAt(0), category, difficulty));
            System.out.println("Question added. Bank now has " + bank.size() + " questions.");
            saveBankQuietly();
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add question: " + e.getMessage());
        }
    }


    /** Compact numbered list used to pick a question for edit/delete. */
    private static void listQuestionTitles() {
        for (int i = 0; i < bank.size(); i++) {
            Question q = bank.get(i);
            System.out.println((i + 1) + ". [" + q.getCategory() + " | "
                    + q.getDifficulty() + "] " + q.getText());
        }
    }

    /**
     * Asks which question to work on. Returns its index, or -1 when the
     * bank is empty, the user cancels with 0/blank, or the number typed
     * is not a valid question number.
     */
    private static int askQuestionIndex(Scanner scanner, String action) {
        if (bank.isEmpty()) {
            System.out.println("No questions yet. Add one from option 1.");
            return -1;
        }
        listQuestionTitles();
        System.out.print("Question number to " + action
                + " (1-" + bank.size() + ", 0 to cancel): ");
        String input = scanner.nextLine().trim();
        if (input.isBlank() || input.equals("0")) {
            System.out.println("Cancelled.");
            return -1;
        }
        int index = InputValidator.parseQuestionIndex(input, bank.size());
        if (index < 0) {
            System.out.println("Please enter a whole number between 1 and "
                    + bank.size() + ".");
        }
        return index;
    }

    /**
     * Menu option 4: edit one question. Pressing Enter at any prompt
     * keeps the current value; the edited question is only stored when
     * every field validates, so a bad edit never corrupts the bank.
     */
    private static void editQuestion(Scanner scanner) {
        System.out.println("\n-- Edit a question --");
        int index = askQuestionIndex(scanner, "edit");
        if (index < 0) {
            return;
        }
        Question current = bank.get(index);
        System.out.println("\nCurrent question:");
        System.out.println(current);
        System.out.println("Press Enter at any prompt to keep the current value.");

        System.out.print("Question text [" + current.getText() + "]: ");
        String text = scanner.nextLine().trim();
        if (text.isBlank()) {
            text = current.getText();
        } else if (InputValidator.isDuplicateQuestion(bank, text, index)) {
            System.out.println("Another question already has that text. Edit cancelled.");
            return;
        }

        String[] options = current.getOptions();
        char letter = 'A';
        for (int i = 0; i < 4; i++) {
            System.out.print("Option " + letter + " [" + options[i] + "]: ");
            String option = scanner.nextLine().trim();
            if (!option.isBlank()) {
                options[i] = option;
            }
            letter++;
        }
        if (InputValidator.hasDuplicateOptions(options)) {
            System.out.println("Options must all be different — "
                    + "two options have the same text. Edit cancelled.");
            return;
        }

        System.out.print("Correct option (A/B/C/D) [" + current.getCorrectOption() + "]: ");
        String answer = scanner.nextLine().trim().toUpperCase();
        char correct = current.getCorrectOption();
        if (!answer.isBlank()) {
            if (answer.length() != 1 || answer.charAt(0) < 'A' || answer.charAt(0) > 'D') {
                System.out.println("Correct option must be A, B, C or D. Edit cancelled.");
                return;
            }
            correct = answer.charAt(0);
        }

        System.out.print("Category [" + current.getCategory() + "]: ");
        String category = scanner.nextLine().trim();
        if (category.isBlank()) {
            category = current.getCategory();
        }

        System.out.print("Difficulty — Easy / Medium / Hard ["
                + current.getDifficulty() + "]: ");
        String difficulty = scanner.nextLine().trim();
        if (difficulty.isBlank()) {
            difficulty = current.getDifficulty();
        } else if (!InputValidator.isValidDifficulty(difficulty)) {
            System.out.println("Difficulty must be Easy, Medium or Hard. Edit cancelled.");
            return;
        }

        try {
            bank.set(index, new Question(text, options, correct, category, difficulty));
            System.out.println("Question " + (index + 1) + " updated.");
            saveBankQuietly();
        } catch (IllegalArgumentException e) {
            System.out.println("Could not update question: " + e.getMessage());
        }
    }

    /** Menu option 5: delete one question, after an explicit yes. */
    private static void deleteQuestion(Scanner scanner) {
        System.out.println("\n-- Delete a question --");
        int index = askQuestionIndex(scanner, "delete");
        if (index < 0) {
            return;
        }
        Question target = bank.get(index);
        System.out.println("\n" + target);
        System.out.print("Delete this question? (y/N): ");
        if (!InputValidator.isYes(scanner.nextLine())) {
            System.out.println("Not deleted.");
            return;
        }
        bank.remove(index);
        System.out.println("Question deleted. Bank now has " + bank.size()
                + " question" + (bank.size() == 1 ? "" : "s") + ".");
        saveBankQuietly();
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
                    + "Use option 6 to save the bank to a file.");
        }
        seedSampleQuestions();
    }

    /** Menu option 6: save the whole bank, reporting success or the failure. */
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

    /** Auto-save after adding, editing or deleting a question; a failure only warns, the question stays in memory. */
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
     * Menu option 7: reload the bank from the file. The current bank is
     * only replaced when the file yields at least one valid question, so a
     * broken or empty file can never wipe out the questions in memory.
     */
    private static void loadBank() {
        if (!Files.exists(BANK_FILE)) {
            System.out.println("No " + QuestionStorage.DEFAULT_FILE
                    + " found. Save the bank first with option 6.");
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
        System.out.print("Your name (press Enter for " + QuizAttempt.DEFAULT_PLAYER + "): ");
        String playerName = scanner.nextLine().trim();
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
        showResult(results, mode, totalMillis, score, timeouts);
        recordAttempt(playerName, mode, filters, score, results.size(),
                totalMillis, timeouts);
    }

    /** Saves a finished quiz to the history and results.csv, then shows its rank. */
    private static void recordAttempt(String playerName, QuizMode mode, String[] filters,
                                      int score, int totalQuestions,
                                      long totalMillis, int timeouts) {
        QuizAttempt attempt = new QuizAttempt(playerName, LocalDateTime.now(),
                mode.getLabel(),
                filters[0].isBlank() ? "All" : filters[0],
                filters[1].isBlank() ? "All" : filters[1],
                score, totalQuestions, totalMillis, timeouts);
        history.add(attempt);
        try {
            ResultStorage.append(attempt, RESULTS_FILE);
            System.out.println("Result saved to " + ResultStorage.DEFAULT_FILE
                    + " for " + attempt.getPlayerName() + ".");
        } catch (IOException e) {
            System.out.println("Warning: result kept in memory, but saving to "
                    + ResultStorage.DEFAULT_FILE + " failed: " + e.getMessage());
        }
        int rank = ResultStorage.rankOf(history, attempt);
        if (rank > 0) {
            System.out.println("Leaderboard rank: #" + rank + " of " + history.size()
                    + " saved result" + (history.size() == 1 ? "" : "s") + ".");
        }
    }

    /** Loads results.csv on startup when it exists; a bad file never stops the app. */
    private static void loadHistoryOnStartup() {
        if (!Files.exists(RESULTS_FILE)) {
            return;
        }
        try {
            ResultStorage.LoadResult result = ResultStorage.load(RESULTS_FILE);
            history.addAll(result.attempts());
            if (!history.isEmpty() || result.skippedRows() > 0) {
                System.out.println("Loaded " + history.size() + " past result"
                        + (history.size() == 1 ? "" : "s") + " from "
                        + ResultStorage.DEFAULT_FILE
                        + skippedNote(result.skippedRows()) + ".");
            }
        } catch (IOException e) {
            System.out.println("Could not read " + ResultStorage.DEFAULT_FILE
                    + " (" + e.getMessage() + "); results history starts empty.");
        }
    }

    /** Menu option 9: most recent attempts first, with overall averages. */
    private static void showHistory() {
        System.out.println("\n-- Results history (" + history.size() + " saved) --");
        if (history.isEmpty()) {
            System.out.println("No results yet. Take a quiz from option 8 and it will be saved here.");
            return;
        }
        double percentSum = 0;
        double best = 0;
        int questionsAnswered = 0;
        for (QuizAttempt attempt : history) {
            percentSum += attempt.getPercent();
            best = Math.max(best, attempt.getPercent());
            questionsAnswered += attempt.getTotalQuestions();
        }
        System.out.println("Average score: " + String.format("%.0f", percentSum / history.size())
                + "% | Best: " + String.format("%.0f", best)
                + "% | Questions answered: " + questionsAnswered);
        int shown = Math.min(history.size(), 20);
        System.out.println("Most recent " + shown + ":");
        for (int i = 0; i < shown; i++) {
            System.out.println((i + 1) + ". " + history.get(history.size() - 1 - i).summaryLine());
        }
    }

    /** Menu option 10: top 10 attempts, best percentage first. */
    private static void showLeaderboard() {
        System.out.println("\n-- Leaderboard (top 10 of " + history.size() + ") --");
        if (history.isEmpty()) {
            System.out.println("No results yet. Take a quiz from option 8 to get on the board.");
            return;
        }
        List<QuizAttempt> top = ResultStorage.leaderboard(history, 10);
        int rank = 1;
        for (QuizAttempt attempt : top) {
            System.out.println(rank + ". " + attempt.getPlayerName()
                    + " — " + attempt.getScore() + "/" + attempt.getTotalQuestions()
                    + " (" + String.format("%.0f", attempt.getPercent()) + "%) | "
                    + attempt.getMode() + " | " + attempt.getCategory()
                    + " | " + attempt.getDifficulty()
                    + " | " + QuizTimer.formatDuration(attempt.getTotalTimeMillis())
                    + " | " + attempt.displayTime());
            rank++;
        }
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
    private static void showResult(List<QuestionResult> results, QuizMode mode,
                                   long totalMillis, int score, int timeouts) {
        double percent = results.isEmpty() ? 0 : 100.0 * score / results.size();
        System.out.println("\n===== Result (" + mode.getLabel() + " mode) =====");
        System.out.println("Score: " + score + " / " + results.size()
                + " (" + String.format("%.0f", percent) + "%)");
        System.out.println("Grade: " + QuizAttempt.gradeFor(percent));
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

}
