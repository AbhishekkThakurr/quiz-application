import java.util.ArrayList;
import java.util.List;

/**
 * Built-in sample question bank (Day 7).
 *
 * Twenty questions — five each from Java, Python, DSA and DBMS, spread
 * across Easy, Medium and Hard — so every category and difficulty
 * filter is playable on the very first run, before the user has added
 * anything of their own. The same twenty questions ship in
 * questions.csv; this class is the fallback used when that file is
 * missing or holds no valid rows.
 */
public final class SampleData {

    private SampleData() {
        // Utility class — no instances.
    }

    /** Returns a fresh, mutable copy of the sample bank. */
    public static List<Question> create() {
        List<Question> bank = new ArrayList<>();

        // Java
        bank.add(new Question(
                "Which keyword is used to create an object in Java?",
                new String[]{"class", "new", "this", "void"}, 'B', "Java", "Easy"));
        bank.add(new Question(
                "What is the size of an int in Java?",
                new String[]{"2 bytes", "4 bytes", "8 bytes", "Depends on the platform"},
                'B', "Java", "Easy"));
        bank.add(new Question(
                "Which of these is NOT a Java access modifier?",
                new String[]{"public", "private", "protected", "friend"},
                'D', "Java", "Medium"));
        bank.add(new Question(
                "Which method signature starts a Java program?",
                new String[]{"public void start()",
                        "public static void main(String[] args)",
                        "static main()",
                        "public main(String args)"},
                'B', "Java", "Medium"));
        bank.add(new Question(
                "Which Java collection does NOT allow duplicate elements?",
                new String[]{"ArrayList", "HashSet", "LinkedList", "Vector"},
                'B', "Java", "Hard"));

        // Python
        bank.add(new Question(
                "Which symbol starts a single-line comment in Python?",
                new String[]{"//", "#", "/*", "--"}, 'B', "Python", "Easy"));
        bank.add(new Question(
                "Which keyword defines a function in Python?",
                new String[]{"func", "def", "function", "lambda"},
                'B', "Python", "Easy"));
        bank.add(new Question(
                "What does len([10, 20, 30]) return in Python?",
                new String[]{"2", "3", "30", "60"}, 'B', "Python", "Medium"));
        bank.add(new Question(
                "What does 2 ** 3 evaluate to in Python?",
                new String[]{"6", "8", "9", "23"}, 'B', "Python", "Medium"));
        bank.add(new Question(
                "Which of these Python types is immutable?",
                new String[]{"list", "dict", "tuple", "set"},
                'C', "Python", "Hard"));

        // DSA
        bank.add(new Question(
                "Which data structure follows Last In, First Out (LIFO)?",
                new String[]{"Queue", "Stack", "Array", "Graph"},
                'B', "DSA", "Easy"));
        bank.add(new Question(
                "Which data structure follows First In, First Out (FIFO)?",
                new String[]{"Stack", "Queue", "Tree", "Graph"},
                'B', "DSA", "Easy"));
        bank.add(new Question(
                "What is the worst-case time complexity of bubble sort?",
                new String[]{"O(n)", "O(n log n)", "O(n^2)", "O(1)"},
                'C', "DSA", "Medium"));
        bank.add(new Question(
                "Which binary tree traversal follows root, left, right order?",
                new String[]{"Inorder", "Preorder", "Postorder", "Reverse inorder"},
                'B', "DSA", "Medium"));
        bank.add(new Question(
                "What is the time complexity of binary search on a sorted array?",
                new String[]{"O(n)", "O(n log n)", "O(log n)", "O(1)"},
                'C', "DSA", "Hard"));

        // DBMS
        bank.add(new Question(
                "Which SQL command retrieves data from a table?",
                new String[]{"INSERT", "SELECT", "UPDATE", "DELETE"},
                'B', "DBMS", "Easy"));
        bank.add(new Question(
                "In ACID, what does the A stand for?",
                new String[]{"Atomicity", "Availability", "Accuracy", "Aggregation"},
                'A', "DBMS", "Easy"));
        bank.add(new Question(
                "What does a primary key do?",
                new String[]{"Allows duplicate values",
                        "Can be null in every row",
                        "Uniquely identifies each row",
                        "Sorts the table automatically"},
                'C', "DBMS", "Medium"));
        bank.add(new Question(
                "Which join returns only the rows that match in both tables?",
                new String[]{"LEFT JOIN", "INNER JOIN", "CROSS JOIN", "FULL OUTER JOIN"},
                'B', "DBMS", "Medium"));
        bank.add(new Question(
                "Which normal form removes transitive dependencies?",
                new String[]{"1NF", "2NF", "3NF", "Denormalised form"},
                'C', "DBMS", "Hard"));

        return bank;
    }
}
