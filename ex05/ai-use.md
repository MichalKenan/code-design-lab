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

---

## AI Implementation Stage (Developer)

### Tool / Model

Claude Code (VS Code extension), model Claude Sonnet 5.5 (claude-sonnet-5-5).

### Role

Developer.

### Main prompt(s)

Act as a Java software developer specializing in concurrent
programming and design patterns. Implement both parts of Exercise 5
(Future and Active Object) independently, following the original
assignment requirements and all the behavior defined in
ex05/lifecycle.md. Read only the original requirements, the original
Q1a.java and Q1b.java skeletons, the lecturer's original
MainTrain1a.java and MainTrain1b.java, and ex05/lifecycle.md.
Preserve the original package and public API, keep the
ExecutorService infrastructure in Q1a, do not use ExecutorService or
any thread pool in Q1b, keep the code simple, and add concise JavaDoc
and comments. Save the implementations in ex05/ai/src/test/Q1a.java
and ex05/ai/src/test/Q1b.java. Compile both, run the lecturer's
original tests without modifying them, and review both against
lifecycle.md. Do not inspect failure-modes-human.md,
failure-modes-ai.md, ai-use.md or reflection.md, do not touch previous
exercises or the final solution, and do not commit or push.

### Inputs provided

- Original Exercise 5 requirements (both parts)
- Original Q1a.java skeleton
- Original Q1b.java skeleton
- Lecturer's original MainTrain1a.java
- Lecturer's original MainTrain1b.java
- ex05/lifecycle.md

### Context

Fresh context: yes

### Implementation locations

- ex05/ai/src/test/Q1a.java
- ex05/ai/src/test/Q1b.java

### Description of the implementations

- **Q1a:** `public <V> Future<V> threadIt(Callable<V> f)` returns
  `es.submit(f)`. The skeleton's single-thread ExecutorService is
  unchanged, so Future and ExecutorService behavior is the standard one.
- **Q1b:** One dedicated worker thread, started in the constructor,
  takes tasks from a `LinkedBlockingQueue` and runs them in order.
  `push` and `close` share a lock. `close` sets a closed flag, enqueues
  a stop marker behind all accepted tasks, and waits (join) for the
  worker to terminate. Tasks pushed after `close` are silently ignored.
  The worker catches `Throwable` from each task and keeps running.
  Interrupts do not drop tasks, and `close` called from inside the
  worker does not join itself. No ExecutorService or thread pool is used.

### Compilation and test results (actually run)

- Both files compiled with `javac` (output to a temporary directory),
  with no errors.
- Lecturer's MainTrain1a (unmodified): printed only `done`; no
  penalty messages.
- Lecturer's MainTrain1b (unmodified): printed only `done`; no
  penalty messages.
- Each test was run once.

### Conclusions based on code inspection only (not tested)

- Repeated `close()` does not start a second shutdown.
- A RuntimeException in a task does not stop the worker.
- Interrupt handling in the worker and in `close`.
- No lost tasks in a push/close race (shared lock and ordering of
  the stop marker).
- `close()` called from inside a task does not wait for itself.
- Q1a rejection after `close()` (RejectedExecutionException) and
  exception propagation through the Future: standard
  ExecutorService behavior, not tested.

### Known limitations / deviations from lifecycle.md

- No known deviation from lifecycle.md was found, but only the
  behavior listed under "actually run" was verified by running code.
- The Q1b queue is unbounded.
- Catching `Throwable` in the Q1b worker also swallows `Error`s, and
  failures are not logged.
- A null task passed to `push` is ignored silently.
- Q1a `close()` calls `shutdown()` as in the skeleton and does not
  block until queued tasks finish.

### Notes

Only the two Java files above were changed during the implementation
stage; ai-use.md is updated afterwards. Nothing was committed.
