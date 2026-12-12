# Quiz Application

A console-based Java app for building a multiple-choice question bank and taking quizzes from it — add questions, list the bank, and play a quiz with a score and grade at the end.

**Status: Week 5 project, Day 2 of 7 done.**

## Features
- Add a question with 4 options (A–D), a correct answer, a category and a difficulty (Easy / Medium / Hard)
- List all questions in the bank with their correct answers
- List questions filtered by category and/or difficulty (blank or "All" matches everything, matching ignores case)
- Take a quiz from a category/difficulty filter, with questions shuffled before the quiz (or kept in bank order if you say no) — shuffling works on a copy, so the bank order never changes
- One answer each, instant feedback after every answer, then a score out of the total, a percentage and a grade
- The bank starts with 8 sample questions (Java, Python and DSA across Easy/Medium/Hard), so every filter is playable on first run
- Input validation: blank question text or options are rejected, and the correct option must be A, B, C or D
- An answer that is not A–D is counted as wrong instead of crashing the quiz
- If input ends at the menu, the app exits cleanly instead of crashing

## Build plan for the week
| Day | Work |
| --- | --- |
| 1 | Project setup, Question model, add / list questions, take a quiz with score ✅ |
| 2 | Categories and difficulty filter, shuffle questions before a quiz ✅ |
| 3 | Timed quiz mode and per-question timer, practice mode with instant feedback |
| 4 | Save and load the question bank from a CSV file |
| 5 | Results history and leaderboard saved to CSV |
| 6 | Edit and delete questions, input validation, cleaner menu |
| 7 | Final polish, sample question bank, complete README |

## Concepts used
Classes and objects, `ArrayList`, loops, switch expressions, `Scanner` input, and validation (blank checks and the A–D answer check) in the `Question` constructor, so a bad question can never enter the bank. Day 2 adds `QuizFilter`: case-insensitive category/difficulty matching (`Question.matchesCategory` / `matchesDifficulty`), distinct category and difficulty lists (`TreeSet`), and `Collections.shuffle` on a copy of the filtered list. Difficulty names are normalised to Easy/Medium/Hard in the constructor so filters match reliably. The quiz loop reads one answer per question, checks it with `Question.isCorrect`, and turns the final percentage into a grade with a small helper method.

## How to run
```bash
javac Question.java QuizFilter.java QuizApp.java
java QuizApp
```

## Example session
```text
===== Quiz Application =====

Questions in bank: 8
1. Add a question
2. List all questions
3. List by category / difficulty
4. Take a quiz
5. Exit
Choose an option: 4

-- Take a quiz --
Categories: All, DSA, Java, Python
Category (press Enter for All): DSA
Difficulties: All, Easy, Medium, Hard
Difficulty (press Enter for All):
Shuffle questions? (Y/n, Enter for yes): n

-- Quiz: 2 questions (DSA | All difficulties, in bank order) --
Type A, B, C or D for each question. Good luck!

Q1. Which data structure follows Last In, First Out (LIFO)?
  A. Queue
  B. Stack
  C. Array
  D. Graph
Your answer: B
Correct!

Q2. What is the time complexity of binary search on a sorted array?
  A. O(n)
  B. O(n log n)
  C. O(log n)
  D. O(1)
Your answer: C
Correct!

===== Result =====
Score: 2 / 2 (100%)
Grade: Excellent!
```
