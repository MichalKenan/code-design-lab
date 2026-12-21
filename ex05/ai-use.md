# AI Use

## Tool / Model

Claude Code (VS Code extension), model Claude Sonnet 5.5 (claude-sonnet-5-5).

## Role

Failure Mode Reviewer.

## Main prompt(s)

Act as a software engineering reviewer specializing in Java
concurrency and design patterns. Read only the original Exercise 5
requirements (both parts), the original Q1a.java and Q1b.java
skeletons, the lecturer's MainTrain1a.java and MainTrain1b.java,
ex05/failure-modes-human.md, and ex05/ai-use.md (documentation only).
Review the four existing failure modes and identify up to four
additional meaningful failure modes, considering both parts of the
exercise together, without repeating existing ones. Focus on
concurrency, correctness, task execution, resource management and
lifecycle. Use simple English, describe each failure mode and its
impact, and do not propose implementation solutions yet. Save them in
ex05/failure-modes-ai.md and update ex05/ai-use.md. Do not modify
other files, do not write Java code, and do not commit.

## Inputs provided

- Original Exercise 5 requirements (both parts)
- Original Q1a.java and Q1b.java skeletons
- Lecturer's MainTrain1a.java and MainTrain1b.java
- ex05/failure-modes-human.md
- ex05/ai-use.md (for documentation purposes only)

## Context

Fresh context: yes

## Notes

Part A and Part B were considered together, without separate sections.
Only failure-modes-ai.md and ai-use.md were modified.
