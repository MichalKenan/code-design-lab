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
