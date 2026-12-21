# AI Use

## Tool / Model
Claude Code (VS Code extension) / Claude Sonnet 5.5 (claude-sonnet-5-5)

## Role
Developer

## Main prompt(s)
"Read the attached assignment instructions and inspect the provided Java skeleton and test files for Exercise 4 (ObservableFuture). Implement a complete solution to the original Exercise 4 requirements independently, without any additional implementation constraints or guardrails. This is the initial unconstrained AI solution." Save to ex04/ai-unconstrained/ObservableFuture.java, keep the package and API, test with the lecturer's unmodified MainTrain1.java, and do not touch other solutions, guardrails or reflection files.

## Inputs provided
- original assignment (Exercise 4 PDF)
- ai-use.md instructions PDF
- Java skeleton (ObservableFuture.java)
- lecturer's test file (MainTrain1.java)
- no spec.md, no guardrails.md

## Context
Fresh context: yes

## Notes
Stage: initial unconstrained AI solution (ex04/ai-unconstrained). Result compiled and the lecturer's test printed only "done".

---

## Stage 2: Review of human-written guardrails (ex04/guardrails-human.md)

### Tool / Model
Claude Code (VS Code extension) / Claude Sonnet 5.5 (claude-sonnet-5-5)

### Role
Reviewer (Java concurrency and design patterns)

### Main prompt(s)
"Act as a software engineering reviewer specializing in Java concurrency and design patterns. Read the original Exercise 4 requirements and ex04/guardrails-human.md. Evaluate each guardrail on technical correctness, clarity and testability, relevance to the original assignment, redundancy or conflicts with other guardrails, unnecessary implementation complexity, and important missing engineering constraints. For each guardrail recommend keep, modify, or remove, with brief reasoning. Distinguish engineering constraints from additional behavioral requirements not defined in the original assignment. Prioritize simplicity and avoid overengineering. Do not implement a solution, do not modify any files, and do not generate the final guardrails.md yet. Present recommendations for my approval."

### Inputs provided
- original assignment (Exercise 4 PDF)
- ai-use.md instructions PDF
- ex04/guardrails-human.md
- (read for context by the reviewer: the existing ex04/ai-unconstrained ObservableFuture.java and ex04/ai-use.md)
- no spec.md, no final guardrails.md

### Context
Fresh context: yes

### Notes
Stage: review only. No code was written and no guardrail files were changed; the output was a set of keep / modify / remove recommendations for the student to approve.
