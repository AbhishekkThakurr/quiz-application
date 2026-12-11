import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Quiz Application — a console-based multiple-choice quiz app.
 *
 * Day 1: add questions to the bank, list them, and take a quiz
 * (every question in order, one answer each, score and grade at the end).
 * The bank starts with three sample Java questions so the quiz is
 * playable straight away.
 */
public class QuizApp {
    private static final List<Question> bank = new ArrayList<>();

    public static void main(String[] args) {
        seedSampleQuestions();
        Scanner scanner = new Scanner(System.in);
        System.out.println("===== Quiz Application =====");
        try {
            while (true) {
                System.out.println();
                System.out.println("Questions in bank: " + bank.size());
                System.out.println("1. Add a question");
                System.out.println("2. List all questions");
                System.out.println("3. Take a quiz");
                System.out.println("4. Exit");
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> addQuestion(scanner);
                    case "2" -> listQuestions();
                    case "3" -> takeQuiz(scanner);
                    case "4", "0", "exit", "quit" -> {
                        System.out.println("Thanks for playing. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option. Please choose 1-4.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput ended. Goodbye!");
        } finally {
            scanner.close();
        }
    }

    /** Three starter questions so the quiz works on first run. */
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
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add question: " + e.getMessage());
        }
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

    private static void takeQuiz(Scanner scanner) {
        if (bank.isEmpty()) {
            System.out.println("No questions in the bank yet. Add some first.");
            return;
        }
        System.out.println("\n-- Quiz: " + bank.size() + " questions --");
        System.out.println("Type A, B, C or D for each question. Good luck!");
        int score = 0;
        int number = 1;
        for (Question q : bank) {
            System.out.println("\nQ" + number + ". " + q.getText());
            char letter = 'A';
            for (String option : q.getOptions()) {
                System.out.println("  " + letter + ". " + option);
                letter++;
            }
            System.out.print("Your answer: ");
            String answer = scanner.nextLine().trim().toUpperCase();
            if (answer.length() == 1 && q.isCorrect(answer.charAt(0))) {
                System.out.println("Correct!");
                score++;
            } else if (answer.length() == 1 && answer.charAt(0) >= 'A' && answer.charAt(0) <= 'D') {
                System.out.println("Wrong. Correct answer: " + q.getCorrectOption()
                        + ". " + q.getOption(q.getCorrectOption()));
            } else {
                System.out.println("Not a valid option — counted as wrong. Correct answer: "
                        + q.getCorrectOption() + ". " + q.getOption(q.getCorrectOption()));
            }
            number++;
        }
        double percent = 100.0 * score / bank.size();
        System.out.println("\n===== Result =====");
        System.out.println("Score: " + score + " / " + bank.size()
                + " (" + String.format("%.0f", percent) + "%)");
        System.out.println("Grade: " + gradeFor(percent));
    }

    private static String gradeFor(double percent) {
        if (percent >= 90) return "Excellent!";
        if (percent >= 70) return "Good job!";
        if (percent >= 50) return "Fair — keep practising.";
        return "Needs more practice.";
    }
}
