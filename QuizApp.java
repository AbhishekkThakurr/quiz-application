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
                System.out.println("3. List by category / difficulty");
                System.out.println("4. Take a quiz");
                System.out.println("5. Exit");
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> addQuestion(scanner);
                    case "2" -> listQuestions();
                    case "3" -> listFiltered(scanner);
                    case "4" -> takeQuiz(scanner);
                    case "5", "0", "exit", "quit" -> {
                        System.out.println("Thanks for playing. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option. Please choose 1-5.");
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
        System.out.println("\n-- Quiz: " + questions.size() + " questions ("
                + filterLabel(filters[0], filters[1]) + (shuffle ? ", shuffled" : ", in bank order") + ") --");
        System.out.println("Type A, B, C or D for each question. Good luck!");
        int score = 0;
        int number = 1;
        for (Question q : questions) {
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
        double percent = 100.0 * score / questions.size();
        System.out.println("\n===== Result =====");
        System.out.println("Score: " + score + " / " + questions.size()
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
