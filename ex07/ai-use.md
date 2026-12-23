# AI Use

## Tool / Model
Claude (Claude Code, Sonnet 5.5)

## Role
Requirements Analyst (behavior gap analysis only, no implementation)

## Main prompt(s)
Independent gap analysis of the original Exercise 7 (MyFuture) requirements. The prompt asked the AI to:
- identify behaviors that are explicitly defined in the original requirements;
- identify missing, unclear, or ambiguous behaviors;
- list different event orderings and relevant edge cases;
- list behavioral decisions to make before implementation, with possible behaviors and trade-offs;
- separate explicit requirements from the AI's own suggestions;
- not assume MyFuture must support every feature of `CompletableFuture`;
- stay practical and concise, write no Java code, propose no implementation details, data structures, or synchronization mechanisms.

Purpose of this interaction: produce `behavior-ai.md` (step 2 of Exercise 7: gap analysis of behavior only).

## Inputs provided
- original assignment (Exercise 7 text from the homework PDF)
- course submission and workflow instructions PDF
- `ex07/ai-use.md` (read only to update this documentation)

Not provided to the AI: `behavior-human.md`, `MainTrain1.java`, any Java source, previous exercise solutions, other repository files.

## Context
Fresh context: yes. This ran in a new Claude Code session whose only inputs were the two assignment documents and the prompt. The AI had not seen the student's solution or `behavior-human.md`, and was told not to read any Java or repository files. Beyond `ex07/ai-use.md`, it only opened `ex07/behavior-ai.md`, which was empty.

## Notes
Work actually performed: the AI created `ex07/behavior-ai.md` (the full gap analysis, written in English) and filled in this file. It changed no other files and made no commit.

The suggestions in `behavior-ai.md` (marked **[S]**) have **not yet been reviewed or accepted** by the student. Decisions will be made later in `behavior-final.md`.

---

# AI Use – Implementation of MyFuture (step 4)

## Tool / Model
Claude (Claude Code, Sonnet 5.5)

## Role
Developer: implement `MyFuture` according to `behavior-final.md` and the required API of Exercise 7.

## Main prompt(s)
The AI was asked to implement `MyFuture` according to the final behavior specification and the Exercise 7 API. The final behavior specification was the authoritative source for expected behavior.

Main requirements in the prompt:
- follow the required API exactly (`set`, `thenDo`, `finallyDo`) and add no other public methods;
- implement all behaviors defined in `behavior-final.md`;
- keep the code simple and readable, with meaningful names and short English comments or Javadoc;
- no overengineering and no new behavioral requirements.

Restrictions in the prompt:
- do not use `CompletableFuture` or any other existing future implementation;
- no thread safety, synchronization, executors, or new threads;
- only read the allowed files; only edit `MyFuture.java`;
- do not modify `MainTrain1.java` or `behavior-final.md`; do not access `final/`; do not commit or push;
- if a contradiction or undefined behavior is found, report it and ask instead of deciding silently;
- do not update `ai-use.md` during implementation.

The prompt also asked for validation: compile, run `MainTrain1` unmodified, review the code against every section of `behavior-final.md`, and report behaviors not covered by the lecturer tests.

## Inputs provided
- original assignment PDF (Exercise 7 section used)
- course submission and workflow instructions PDF
- `ex07/behavior-final.md` (read)
- `ex07/ai/src/test/MyFuture.java` (read: the empty skeleton, then edited)
- `ex07/ai/src/test/MainTrain1.java` (read, not modified)

Not read during implementation: `behavior-human.md`, `behavior-ai.md`, `ai-use.md`, `reflection.md`, anything under `final/`, previous exercises.

## Context
Fresh context: yes, with respect to the earlier exercise stages. The AI saw no student solution, no gap analysis, and no other repository files. It only had the two PDFs, the prompt, and the three allowed files. The Claude Code session also gave it the git branch and the recent commit messages automatically (for example "Finalize MyFuture behavior specification"). It did not open any files from them.

## Notes
**Work actually performed:** the AI replaced the skeleton in `ex07/ai/src/test/MyFuture.java` with an implementation. It stores the value, a `hasValue` flag (so `set(null)` is different from "not set"), and a list of pending actions. `thenDo` and `finallyDo` share a private `register` method. It runs the action immediately if the value exists, and otherwise queues it. `set` ignores repeated calls and runs the queued actions in registration order, synchronously. `thenDo` and `finallyDo` throw `NullPointerException` for a null callback. Exceptions from actions are not caught, so they propagate to the caller.

**Files modified:** only `ex07/ai/src/test/MyFuture.java` (plus this file, in a separate documentation step). Nothing was committed or pushed.

**Requirements implemented:** all sections of `behavior-final.md` (basic behavior, event ordering, repeated set, multiple chains, chains without `finallyDo`, null values, exception propagation, null callbacks, synchronous execution, API limited to three methods).

**Validation actually performed:**
- `MyFuture.java` and `MainTrain1.java` compiled with `javac` into a temporary folder outside the repository.
- `MainTrain1` was run unmodified. Output: `result1: 84`, `result2: 126`, `result3: 42`, `done`. No failure messages were printed.

**Reviewed but not tested:** the code was checked against each section of `behavior-final.md` by reading only. `MainTrain1` does not cover these behaviors, and no extra tests were written or run for them:
- registering an action after the value is set (immediate execution);
- ignoring repeated `set` calls;
- `set(null)` and a null function result;
- `set` with no registered actions;
- multiple registrations on one future;
- chains without `finallyDo`;
- exception propagation;
- `NullPointerException` for null callbacks.

**Limitations and issues:**
- No contradictions or undefined behaviors in `behavior-final.md` were found, so no clarification was requested.
- If an action throws during `set`, the actions queued after it on the same future are not executed. This is allowed by section 7 (execution of other independent actions is not guaranteed).
- Execution order between independent chains is registration order. This is incidental, because the spec does not guarantee it.
- Thread safety and reentrant calls are out of scope, as specified.

**Student review status:** the student has not yet reviewed, approved, or changed this implementation. Any decision to accept, change, or reject it will be made later, in `final/` and `reflection.md`.
