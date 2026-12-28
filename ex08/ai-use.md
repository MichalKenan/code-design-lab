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
