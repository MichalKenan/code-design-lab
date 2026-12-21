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

---

## Stage 3: Guarded AI solution (ex04/ai-guarded)

### Tool / Model
Claude Code (VS Code extension) / Claude Sonnet 5.5 (claude-sonnet-5-5)

### Role
Developer (Java concurrent programming and design patterns)

### Main prompt(s)
"Act as a Java software developer specializing in concurrent programming and design patterns. Implement Exercise 4 (ObservableFuture) independently, following both the original assignment requirements and all the final guardrails." Use only the original Exercise 4 requirements, the original ObservableFuture.java skeleton, the lecturer's original MainTrain1.java test, and ex04/guardrails.md. Preserve the original package and public API, keep the implementation as simple as possible, save it to ex04/ai-guarded/src/test/ObservableFuture.java, compile and run the lecturer's unmodified MainTrain1 (using a temporary directory for build artifacts), and review the result against each of the nine guardrails. Do not inspect or reuse ai-unconstrained/, do not read guardrails-human.md, ai-use.md or reflection.md, do not create the final solution, do not modify any other repository file, and do not commit or push.

### Inputs provided
- original assignment (Exercise 4 PDF)
- ai-use.md instructions PDF
- original ObservableFuture.java skeleton
- lecturer's original test file (MainTrain1.java, stored as ex04/ai-guarded/src/test/MainTrain.java)
- ex04/guardrails.md (final guardrails, nine items)
- no spec.md; the previous unconstrained solution and guardrails-human.md were not provided

### Context
Fresh context: yes (this stage was run as a separate task; the earlier solution and human guardrails were deliberately excluded)

### Notes
Stage: guarded AI solution. Implementation location: ex04/ai-guarded/src/test/ObservableFuture.java.

Implementation summary: ObservableFuture<V> extends java.util.Observable. The constructor starts one daemon thread that blocks on future.get() (no polling). On success it stores the value (volatile) and sets the done flag under a short synchronized block, then calls notifyObservers() outside the lock. get() returns the stored value or null without waiting. addObserver is overridden: under the same lock it either registers the observer or, if the computation has already finished, calls the observer's update immediately (outside the lock). InterruptedException restores the interrupt flag and ends the thread; ExecutionException and CancellationException end the thread silently, leaving get() as null and sending no notification.

Test results: the implementation compiled with javac (only the expected deprecation notes for java.util.Observable). Running the lecturer's unmodified MainTrain1 printed only "done", with no penalty messages. The test file is saved as MainTrain.java but declares public class MainTrain1, so for the run it was copied unchanged as MainTrain1.java into a temporary scratchpad directory; no repository file was modified for this.

Guardrail review: the AI reviewed the code against all nine guardrails by reading it and judged each satisfied by design. Only the lecturer's MainTrain1 test was actually executed; the failure, cancellation, interrupt and late-observer paths were not exercised by any test, so those guardrails (2, 4, 6) are verified by code inspection only.

Known limitations / deviations: no deviation from the guardrails was identified. Trade-offs: java.util.Observable is deprecated (required by the assignment and test); one daemon thread per instance is simple but costlier than a shared executor with many instances; a late observer's update runs on the calling thread with a null argument; failed or cancelled futures produce no notification at all (as guardrail 4 requires). The skeleton was extended with "extends Observable" and a generic type parameter, as required by guardrail 9 and the test.
