# Quiz Application

A console-based Java app for building a multiple-choice question bank and taking quizzes from it — add questions, list the bank, and play a quiz with a score and grade at the end.

**Status: Week 5 project, Day 1 of 7 done.**

## Features
- Add a question with 4 options (A–D), a correct answer, a category and a difficulty (Easy / Medium / Hard)
- List all questions in the bank with their correct answers
- Take a quiz: every question in order, one answer each, instant feedback after every answer, then a score out of the total, a percentage and a grade
- The bank starts with 3 sample Java questions, so the quiz is playable on first run
- Input validation: blank question text or options are rejected, and the correct option must be A, B, C or D
- An answer that is not A–D is counted as wrong instead of crashing the quiz
- If input ends at the menu, the app exits cleanly instead of crashing

## Build plan for the week
| Day | Work |
| --- | --- |
| 1 | Project setup, Question model, add / list questions, take a quiz with score ✅ |
| 2 | Categories and difficulty filter, shuffle questions before a quiz |
| 3 | Timed quiz mode and per-question timer, practice mode with instant feedback |
| 4 | Save and load the question bank from a CSV file |
| 5 | Results history and leaderboard saved to CSV |
| 6 | Edit and delete questions, input validation, cleaner menu |
| 7 | Final polish, sample question bank, complete README |

## Concepts used
Classes and objects, `ArrayList`, loops, switch expressions, `Scanner` input, and validation (blank checks and the A–D answer check) in the `Question` constructor, so a bad question can never enter the bank. The quiz loop reads one answer per question, checks it with `Question.isCorrect`, and turns the final percentage into a grade with a small helper method.

## How to run
```bash
javac Question.java QuizApp.java
java QuizApp
```

## Example session
```text
===== Quiz Application =====

Questions in bank: 3
1. Add a question
2. List all questions
3. Take a quiz
4. Exit
Choose an option: 3

-- Quiz: 3 questions --
Type A, B, C or D for each question. Good luck!

Q1. Which keyword is used to create an object in Java?
  A. class
  B. new
  C. this
  D. void
Your answer: B
Correct!

Q2. What is the size of an int in Java?
  A. 2 bytes
  B. 4 bytes
  C. 8 bytes
  D. Depends on the platform
Your answer: B
Correct!

Q3. Which of these is NOT a Java access modifier?
  A. public
  B. private
  C. protected
  D. friend
Your answer: D
Correct!

===== Result =====
Score: 3 / 3 (100%)
Grade: Excellent!
```
