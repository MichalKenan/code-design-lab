# AI Use

## Architect

### Tool / Model

Claude Code (VS Code extension), model Claude Sonnet 5.6 (`claude-sonnet-5-6`).

### Role

Architect only. No implementation and no review.

### Main prompt(s)

One prompt. Its main parts, quoted:

> Act as a software architect specializing in Java concurrency and software design patterns. We are working on Exercise 8 (Pipe / Stream) of the Code Design Lab course, following the Architecture First + Multi-Agent Handoff workflow. Your role is Architect only. Do not implement the solution.

> Propose a simple, clear architecture that satisfies the original Exercise 8 requirements. Save your proposal in `ex08/architecture.md`. The architecture must address: components, responsibilities, thread ownership, queue management, generic type flow, chaining, stop propagation.

> Identify important concurrency risks and any ambiguous requirements that require architectural or behavioral decisions. Clearly distinguish explicit assignment requirements from your proposed design decisions and assumptions. Keep the architecture generic. Use simple English and avoid overengineering.

The prompt also listed the allowed input files and these restrictions: no Java code or pseudocode, no changes to Java files, no reading of previous exercises or `ex08/final/`, no review or final architecture, and no Git write operations.

### Inputs provided

- Original assignment PDF (focus on Exercise 8)
- Course workflow instructions PDF (focus on Exercise 8 and AI-use documentation)
- `ex08/ai-developer/src/test/Pipe.java` (skeleton)
- `ex08/ai-developer/src/test/Stoppable.java`
- `ex08/ai-developer/src/test/MainTrain1.java`
- `ex08/architecture.md` (empty at the start)
- `ex08/ai-use.md` (blank template, for documentation)

The tool also added some context automatically: a Git status with file and folder names (including names under `ex08/`), recent commit titles, and a note that `ex08/final/src/test/MainTrain1.java` was open in the editor. None of those other files were opened.

### Context

Fresh context: yes (no earlier turns in the conversation).

### Notes

- Work performed: wrote the architecture proposal in `ex08/architecture.md` and this section.
- No code was written, compiled or run.

## Developer

### Tool / Model

Claude Code (VS Code extension), model Claude Sonnet 5.6 (`claude-sonnet-5-6`).

### Role

Developer only: implementation and testing. No architecture changes and no review.

### Main prompt(s)

One implementation prompt. Its main parts, quoted:

> You are acting as the AI Developer for Exercise 8. Your task is to implement the exercise according to the lecturer's instructions, the original exercise requirements and the approved final architecture.

> Follow the approved architecture without introducing unnecessary complexity or additional mechanisms. Keep the implementation simple, readable and type-safe. Preserve the original `Stoppable.java` and `MainTrain1.java` without modifications. If you identify a conflict, ambiguity or significant flaw in the approved architecture, report it instead of silently changing the design.

> Compile the implementation and run the lecturer's original `MainTrain1.java` without modifying it. Also create and run additional temporary tests [...] Keep all additional test files and compiled class files outside the repository.

The prompt also listed the required test cases and these restrictions: only the listed files may be read, only `Pipe.java` may be modified, no documentation updates, no Git history or previous AI conversations, and no staging, commits or pushes.

A second prompt, later in the same session, asked for this documentation section.

### Inputs provided

- Original assignment PDF, attached (Exercise 8 requirements)
- Course workflow instructions PDF, attached (Exercise 8 workflow and AI-use documentation)
- `ex08/architecture-final.md`
- `ex08/ai-developer/src/test/Pipe.java` (skeleton)
- `ex08/ai-developer/src/test/Stoppable.java`
- `ex08/ai-developer/src/test/MainTrain1.java`
- `ex08/ai-use.md` (only in the documentation step)

The tool also added some context automatically, including a Git status and recent commit titles. No other repository files were opened.

### Context

Fresh context: yes for the implementation. The documentation request continued the same Developer session.

### Notes

- Implementation: wrote `add`, `filter`, `map`, `forEach`, `stop` and the worker loop in `ex08/ai-developer/src/test/Pipe.java`. `Stoppable.java` and `MainTrain1.java` were not modified.
- Compilation: JDK 21, `javac -Xlint:all`, no warnings.
- Lecturer's test: `MainTrain1` printed only `done` on the first run and on 100 repeated runs.
- Additional tests (temporary, outside the repository): 162 checks, 0 failures, and no failures in 30 repeated runs. They covered pipeline lengths, operation orders and generic types, FIFO order, blocking on full queues, stop with full queues, worker termination and thread leaks, idle CPU use, unconfigured and repeated stop, add and configuration after stop, repeated configuration, nulls, `RuntimeException` and interrupted add.
- Issues during testing: the first version of the additional tests had two wrong assertions (a miscounted queue capacity and a racy thread count). The tests were corrected; `Pipe.java` was not changed.
- Architecture conflicts: none found.
- Limitations confirmed by small probes:
  - An `Error` thrown by a user function ends the worker, because only `RuntimeException` is caught.
  - A user function that interrupts its own worker thread can cause the forwarded element to be lost.
  - Data added before the last stage is configured is silently dropped (outside the stated assumptions).
- Noted from reading the code, not tested: behavior for a null `Predicate`, `Function` or `Consumer` is not specified and not validated; skipped elements are not logged.
- Not tested: overlapping `add` and `stop`, and `stop` called from several threads or from inside a user function.

## Reviewer

### Tool / Model

Claude Code (VS Code extension), model Claude Sonnet 5.6 (`claude-sonnet-5-6`).

### Role

Reviewer only: independent review and testing. No code, architecture or implementation changes.

### Main prompt(s)

One review prompt. Its main parts, quoted:

> You are acting as the AI Reviewer for Exercise 8. Your task is to independently review the Developer's implementation against the lecturer's instructions, the original exercise requirements and the approved final architecture.

> Distinguish between: Violations of the original exercise requirements. Deviations from the approved architecture. Implementation bugs. Accepted architecture limitations. Optional improvements.

> Compile the Developer's implementation and run the lecturer's original `MainTrain1.java` without modifying it. Create and run additional temporary tests where needed to verify potential issues and relevant edge cases.

> Do not rely solely on passing tests. Review the implementation itself for concurrency issues that may not appear during testing.

The prompt also listed the review focus areas and the report structure, and these restrictions: only the listed files may be read, only `ex08/review-ai.md` may be modified, no Git history, previous AI conversations or Developer reports, and no staging, commits or pushes.

A second prompt, later in the same session, asked for this documentation section.

### Inputs provided

- Original assignment PDF, attached (Exercise 8 requirements)
- Course workflow instructions PDF, attached (lecturer's general instructions and Exercise 8 workflow)
- `ex08/architecture-final.md`
- `ex08/ai-developer/src/test/Pipe.java`
- `ex08/ai-developer/src/test/Stoppable.java`
- `ex08/ai-developer/src/test/MainTrain1.java`
- `ex08/review-ai.md` (empty at the start)
- `ex08/ai-use.md` (only in the documentation step, after the review was written)

The tool also added some context automatically, including a Git status (which listed `ex08/ai-developer/src/test/Pipe.java` as modified) and recent commit titles. No other repository files were opened.

### Context

Fresh context: yes for the review. The documentation request continued the same Reviewer session.

### Notes

- Review performed: checked the implementation against the exercise requirements and the final architecture, including generic type safety, thread lifecycle, queue behavior, concurrency, stop propagation and exception handling. The report is in `ex08/review-ai.md`.
- Compilation: JDK 21 on Windows, `javac -Xlint:all` on `Pipe.java`, `Stoppable.java` and `MainTrain1.java`, no warnings.
- Lecturer's test: `MainTrain1` (the copy in `ai-developer`, unmodified) printed only `done` on the first run and on 100 repeated runs.
- Additional tests (temporary, outside the repository): 25 checks, all passed in three consecutive runs. They covered FIFO order, blocking at capacity, stop with blocked producers and full queues, worker termination, repeated `add`/`stop` races, reconfiguration, nulls, `RuntimeException` and interrupts.
- Issues during testing: two checks failed at first because the test added too few elements to block the producer. The test was corrected; `Pipe.java` was not changed.
- Main findings: no violations of the exercise requirements, deviations from the architecture or implementation bugs within the stated assumptions. Edge cases:
  - Low: an `Error` thrown by a user function ends the worker, and the producer then blocks when the queue fills.
  - Low: `null` functions are accepted without validation.
  - Informational: elements reaching an unconfigured Pipe are silently discarded (outside the stated assumptions).
  - Informational: an interrupt flag set by a user function can drop the forwarded element (matches the architecture).
- Recommendation: the implementation can be accepted as it is. Adding `Objects.requireNonNull` checks is optional.
- Limitations and uncertainties:
  - Passing tests do not prove the absence of race conditions, and no stress tool such as jcstress was used.
  - Only one JDK and operating system were used.
  - The lecturer's hidden `MainTest1` was not available, and `MainTrain1.java` was not compared with a separate original.
  - The `map(null)` case and the element loss caused by `null` functions come from reading the code, not from a test.
