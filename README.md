# Quiz Application

A console-based Java app for building a multiple-choice question bank and taking quizzes from it — add questions, list the bank, and play a quiz with a score and grade at the end.

**Status: Week 5 project, complete (Day 7 of 7 done).**

## Features
- Add a question with 4 options (A–D), a correct answer, a category and a difficulty (Easy / Medium / Hard)
- List all questions in the bank with their correct answers
- List questions filtered by category and/or difficulty (blank or "All" matches everything, matching ignores case)
- Take a quiz from a category/difficulty filter, with questions shuffled before the quiz (or kept in bank order if you say no) — shuffling works on a copy, so the bank order never changes
- Two quiz modes: **Practice** (instant feedback after every answer, no time pressure) and **Timed** (a per-question time limit — 30 seconds by default, 1–300 allowed — with feedback held back until an end review)
- In Timed mode an answer that arrives after the limit counts as a time out, even if the letter was right; the result shows total time, average time per question, the time-out count and a per-question review (your answer, correct answer, verdict, time taken)
- One answer each, then a score out of the total, a percentage and a grade
- The question bank is saved to and loaded from `questions.csv` (one row per question: text, options A–D, correct option, category, difficulty)
- On startup the app loads `questions.csv` when it exists; with no file (or no valid rows in it) it falls back to the 20 built-in sample questions in `SampleData` (five each from Java, Python, DSA and DBMS — 8 Easy, 8 Medium, 4 Hard), so every filter is playable on first run; the same 20 questions ship in `questions.csv`
- Adding, editing or deleting a question auto-saves the bank; menu options 6 and 7 save and reload the bank manually
- Edit a question (menu option 4): pick it by number from a compact list, press Enter at any prompt to keep the current value, and the edit is stored only when every field validates — a bad edit is cancelled with the bank unchanged
- Delete a question (menu option 5): pick it by number, see the full question, and confirm with an explicit `y`/`yes` — anything else keeps it
- CSV quoting follows the usual rules — fields with commas or quotes are wrapped in double quotes and inner quotes are doubled — so questions like "Last In, First Out (LIFO)?" survive a save/load round trip
- Invalid rows in the CSV (wrong field count, blank text/options, a correct option that is not A–D) are skipped with a count, never fatal; a manual load only replaces the bank when the file yields at least one valid question
- Input validation: blank question text or options are rejected, the correct option must be A, B, C or D, duplicate question text and duplicate options (ignoring case) are rejected, and difficulty must be Easy, Medium or Hard — enforced in the `Question` constructor too, so bad CSV rows are skipped on load
- The menu is grouped into Question bank (options 1–7), Quiz (option 8) and Results (options 9–10), with Exit as option 11
- An answer that is not A–D is counted as wrong instead of crashing the quiz
- Every finished quiz asks for your name first (blank means Guest) and is saved to `results.csv` — player, date/time, mode, category, difficulty, score, total questions, total time and time outs — appended row by row, so the history only grows
- Results history (menu option 9): average score, best score, total questions answered, and the 20 most recent attempts, newest first
- Leaderboard (menu option 10): the top 10 attempts ranked by percentage, then correct answers, then faster finish, then earlier attempt; after each quiz the app shows your rank among all saved results
- Past results are loaded from `results.csv` on startup; invalid rows are skipped with a count, never fatal, and names containing commas survive the CSV quoting
- If input ends at the menu, the app exits cleanly instead of crashing

## Build plan for the week
| Day | Work |
| --- | --- |
| 1 | Project setup, Question model, add / list questions, take a quiz with score ✅ |
| 2 | Categories and difficulty filter, shuffle questions before a quiz ✅ |
| 3 | Timed quiz mode and per-question timer, practice mode with instant feedback ✅ |
| 4 | Save and load the question bank from a CSV file ✅ |
| 5 | Results history and leaderboard saved to CSV ✅ |
| 6 | Edit and delete questions, input validation, cleaner menu ✅ |
| 7 | Final polish, sample question bank, complete README ✅ |

## Concepts used
Classes and objects, `ArrayList`, loops, switch expressions, `Scanner` input, and validation (blank checks and the A–D answer check) in the `Question` constructor, so a bad question can never enter the bank. Day 2 adds `QuizFilter`: case-insensitive category/difficulty matching (`Question.matchesCategory` / `matchesDifficulty`), distinct category and difficulty lists (`TreeSet`), and `Collections.shuffle` on a copy of the filtered list. Difficulty names are normalised to Easy/Medium/Hard in the constructor so filters match reliably. The quiz loop reads one answer per question, checks it with `Question.isCorrect`, and turns the final percentage into a grade with a small helper method. Day 3 adds `QuizMode` (an enum: Practice vs Timed, parsed from the menu input), `QuizTimer` (per-question timing with `System.nanoTime()`, time-out checks and duration formatting) and `QuestionResult` (one answer's letter, time and verdict, so timed feedback can be deferred to the end review). Day 4 adds `QuestionStorage`: writing the bank with `Files.writeString`, a character-by-character CSV parser that honours quoted fields (commas, doubled quotes and line breaks inside fields, CRLF line endings), header-row detection, and row-by-row validation through the `Question` constructor so bad rows are skipped instead of crashing the load. Day 5 adds `QuizAttempt` (one finished run: player, timestamp, filter, mode, score, time, time outs — validated in the constructor, with the grade bands moved into it) and `ResultStorage`: appending attempts to `results.csv` with an ISO date-time, loading them back through the same CSV parser `QuestionStorage` uses (its helpers are now package-private and shared), and ranking with a `Comparator` chain — percentage, then score, then total time, then timestamp. Day 6 adds `InputValidator` (question-number parsing, difficulty check, duplicate-option and duplicate-question detection, explicit-yes confirmation) and edit/delete flows in `QuizApp` that reuse the `Question` constructor validation, so an edited question is held to exactly the same rules as a new one. Day 7 moves the starter bank into `SampleData` and grows it to 20 questions (Java, Python, DSA, DBMS), mirrored row for row in `questions.csv` so the file and the built-in fallback can never drift apart in content.

## How to run
```bash
javac Question.java InputValidator.java QuizFilter.java QuizMode.java QuizTimer.java QuestionResult.java QuestionStorage.java QuizAttempt.java ResultStorage.java SampleData.java QuizApp.java
java QuizApp
```

## Example session
```text
===== Quiz Application =====
Loaded 20 questions from questions.csv.

Questions in bank: 20 | Results saved: 0
-- Question bank --
1. Add a question
2. List all questions
3. List by category / difficulty
4. Edit a question
5. Delete a question
6. Save question bank to questions.csv
7. Load question bank from questions.csv
-- Quiz --
8. Take a quiz
-- Results --
9. Results history
10. Leaderboard (top 10)
11. Exit
Choose an option: 8

-- Take a quiz --
Your name (press Enter for Guest): Thakur
Categories: All, DBMS, DSA, Java, Python
Category (press Enter for All): DSA
Difficulties: All, Easy, Medium, Hard
Difficulty (press Enter for All): Easy
Shuffle questions? (Y/n, Enter for yes): n
Mode: 1. Practice (instant feedback after every answer, no time limit)
      2. Timed (per-question time limit, feedback only in the end review)
Choose mode (Enter for Practice): 2
Seconds per question (Enter for 30, 1-300): 30

-- Quiz: 2 questions (DSA | Easy, in bank order, Timed mode, 30s per question) --
Type A, B, C or D for each question. Good luck!
Answers after the time limit count as time outs. Feedback comes in the review at the end.

Q1. Which data structure follows Last In, First Out (LIFO)?
  A. Queue
  B. Stack
  C. Array
  D. Graph
  (time limit: 30s)
Your answer: B

Q2. Which data structure follows First In, First Out (FIFO)?
  A. Stack
  B. Queue
  C. Tree
  D. Graph
  (time limit: 30s)
Your answer: B

===== Result (Timed mode) =====
Score: 2 / 2 (100%)
Grade: Excellent!
Total time: 9s (average 4.5s per question)
Time outs: 0

-- Review --
Q1. [DSA | Easy] Which data structure follows Last In, First Out (LIFO)?
     You: B | Correct: B. Stack | Correct | 4.1s
Q2. [DSA | Easy] Which data structure follows First In, First Out (FIFO)?
     You: B | Correct: B. Queue | Correct | 4.9s
Result saved to results.csv for Thakur.
Leaderboard rank: #1 of 1 saved result.
```
