# AI Use

## Tool / Model
Claude Code (VS Code extension), model Claude Sonnet 5.5 (`claude-sonnet-5-5`).

## Role
Developer. This was the code-first step: solve the exercise directly, with no tests-first material. The output is in `ex03/ai-code-first/`.

## Main prompt(s)
"Solve exercise 3 directly using the attached assignment description, including its class diagram and Shunting Yard diagram, and the supplied exercise files. Implement the solution in `ex03/ai-code-first/`, using `package test` and following the required class structure and method signatures. Create `Q3.java` as required; it was not included in the supplied files. Use the supplied `MainTrain.java` to check the solution and report the results. If a test fails, explain what happened."

Restrictions given in the prompt: do not read or modify `tests-human.md`, `tests-ai.md`, `tests-final.md`, `ai-tests-first/` or `final/`. Do not commit or push.

## Inputs provided
- The course assignment PDF (general rules and the Exercise 3 / Tests First description).
- The Exercise 3 homework PDF (Interpreter pattern): the class diagram, the Shunting Yard activity diagram and the `Q3.calc` signature.
- The supplied stub files in `ex03/ai-code-first/src/test/`: `Expression`, `Number`, `BinaryExpression`, `Plus`, `Minus`, `Mul`, `Div` and `MainTrain`.

Files read in the repo: `ex03/ai-use.md`, `ai-code-first/.classpath`, and the stubs listed above. `tests-human.md`, `tests-ai.md`, `tests-final.md`, `ai-tests-first/` and `final/` were not read or modified. The only access to them was a directory listing (`find`) that showed their names.

## Context
Fresh context: yes. The session started with no previous solution or test documents. The only inputs were the two PDFs, the prompt and the stub files.

## Notes
- Files written: `Expression`, `Number`, `BinaryExpression` (abstract), `Plus`, `Minus`, `Mul`, `Div` and the new `Q3.java`. All are in `ex03/ai-code-first/src/test/`.
- Assumptions: no unary minus, whitespace is ignored, and operators are left-associative.
- `MainTrain` results: tests 1-4 pass. Test 5 fails (`wrong implementation to Q3 test5 (-10)`). `calc("7.5*(4.3+(6-12.3))/(0-3.0)")` returns `5.000000000000003`, because of double rounding, and the test checks `!= 5` exactly. Plain Java evaluating the same expression with doubles gives the same value, so this is not a parsing or precedence bug. I did not round the result to make the test pass.
- `MainTrain.java` was not modified.

---

# AI Use: additional test proposals (`tests-ai.md`)

## Tool / Model
Claude Code (VS Code extension), model Claude Sonnet 5.5 (`claude-sonnet-5-5`).

## Role
Test reviewer. This was the tests-first step: propose additional test cases for `Q3.calc` only. No implementation was written. The output is `ex03/tests-ai.md`.

## Main prompt(s)
"Review the attached exercise 3 description and propose additional test cases for `Q3.calc`. You may read `ex03/tests-human.md` to avoid repeating my existing tests. Do not read `ex03/ai-code-first/`, `ex03/ai-tests-first/`, `ex03/final/`, or any existing implementation. Write your suggestions to `ex03/tests-ai.md`. For each test, include the input, the expected result or behavior, and what the test checks. If the exercise does not clearly define a behavior, mark it as an assumption or an open question rather than presenting it as a requirement. Do not implement the exercise or modify `tests-human.md` or `tests-final.md`. Update `ex03/ai-use.md` with a brief and accurate record of this session. Do not commit or push."

## Inputs provided
- The course assignment PDF (general rules and the Exercise 3 / Tests First description).
- The Exercise 3 homework PDF (Interpreter pattern): the class diagram, the Shunting Yard activity diagram and the `Q3.calc` signature.

Files read in the repo: `ex03/tests-human.md` (allowed by the prompt), `ex03/ai-use.md` (to update it), and `ex03/tests-ai.md` (a one-line placeholder). `ex03/ai-code-first/`, `ex03/ai-tests-first/` and `ex03/final/` were not opened. A directory listing of `ex03/` showed their names, and a byte count was taken of `tests-final.md`, but its content was not read.

## Context
Fresh context: yes. The session started with no earlier conversation and no implementation in view. One caveat: `ai-use.md` describes the earlier code-first session, and reading it to update it showed this session its notes, including the `MainTrain` floating-point result and the assumptions made there. The tests in `tests-ai.md` come from the exercise description and `tests-human.md`. The floating-point section (H) builds on the `tests-human.md` note, which itself quotes that result.

## Notes
- Files changed: `ex03/tests-ai.md` (written, replacing the placeholder) and `ex03/ai-use.md` (this section added; the earlier section is unchanged).
- Not touched: `tests-human.md`, `tests-final.md`, and all implementation folders.
- Tests were not run. There is no implementation in this step, so the expected values come from reasoning about the exercise and from exact arithmetic.
- Behavior the exercise does not define is marked "Assumption" or "Open question" in the file: unary operators, whitespace, division by zero, unusual number formats, empty and null input, the floating-point rule.

---

# AI Use: tests-first implementation (`ai-tests-first/`)

## Tool / Model
Claude Code (VS Code extension), model Claude Sonnet 5.5 (`claude-sonnet-5-5`).

## Role
Developer. This was the tests-first implementation step: implement the exercise using the exercise description and `tests-final.md`. The output is in `ex03/ai-tests-first/`.

## Main prompt(s)
"Implement exercise 3 using the two attached course PDFs, the supplied Java starting files already in the repository, and `ex03/tests-final.md`. Before implementing, read the exercise 3 requirements and diagrams in the attached PDFs, `ex03/tests-final.md`, and the supplied starting files under `ex03/ai-tests-first/src/test/`, including `MainTrain.java`. Do not read `ex03/ai-code-first/`, `ex03/final/`, `tests-human.md`, `tests-ai.md`, or any earlier implementation. Write the implementation under `ex03/ai-tests-first/`, using `package test`. Follow the class diagram and required `Q3.calc` signature. Create `Q3.java`. Run the supplied `MainTrain` and test the behaviors in `tests-final.md`. Report the results and explain any failures. Keep temporary test files and build output out of Git. Update `ex03/ai-use.md` with an accurate entry. Do not modify the tests, `ai-code-first/`, or `final/`. Do not commit or push."

## Inputs provided
- The course assignment PDF and the Exercise 3 homework PDF (class diagram, Shunting Yard activity diagram, `Q3.calc` signature).
- `ex03/tests-final.md`.
- The supplied stub files in `ex03/ai-tests-first/src/test/`: `Expression`, `Number`, `BinaryExpression`, `Plus`, `Minus`, `Mul`, `Div` and `MainTrain`.

Files read in the repo: `ex03/tests-final.md`, the stubs listed above, and `ex03/ai-use.md` (to update it; this showed the notes of the earlier sessions, including the `MainTrain` test 5 floating-point result). `ai-code-first/`, `final/`, `tests-human.md` and `tests-ai.md` were not read.

## Context
Fresh context: yes, with one caveat: reading `ai-use.md` to update it exposed the earlier sessions' notes (not their code). The implementation itself was written from the PDFs and `tests-final.md`.

## Notes
- Files written: `Expression`, `Number`, `BinaryExpression` (abstract), `Plus`, `Minus`, `Mul`, `Div` and the new `Q3.java`, all in `ex03/ai-tests-first/src/test/`.
- Design: `Q3.calc` validates and converts the string to a postfix queue with Shunting Yard (left-associative, so `8-3-2` = 3), then builds the `Expression` tree from the postfix queue. Invalid input throws `IllegalArgumentException`. The final result is rounded to the nearest integer when within `1e-12` of it (finite values only), as chosen in `tests-final.md`.
- Results: the supplied `MainTrain` printed only `done` (all 5 tests pass, including test 5). A temporary harness (outside the repo, in the scratchpad) covering every row of `tests-final.md` (valid, invalid, division by zero, floating-point, repeated calls, expression classes) had 0 failures.
- Build output and the temporary harness were kept outside the repository. Tests, `ai-code-first/` and `final/` were not modified. Nothing was committed or pushed.
