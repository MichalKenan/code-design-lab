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
