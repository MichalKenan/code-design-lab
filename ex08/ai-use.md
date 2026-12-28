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
