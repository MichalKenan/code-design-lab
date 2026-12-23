# Independent Review – Exercise 6 (ParMaxSearcher)

Reviewed files: `ParMaxSearcher.java`, `BinTree.java`, `MainTrain.java` (in `ex06/ai-implementation/src/test/`).

## Summary

The implementation is correct and meets the assignment. I found **no correctness bugs** and **no compliance problems**. The remaining points are limitations and optional optimizations, not defects.

## Tests actually performed

I compiled copies of the three files in a scratch folder. The repo was not touched. JDK 21, 8 cores.

| Test | Result |
|---|---|
| Lecturer's `MainTrain` (depth 10), run 10 times | All 10 runs printed only `done`. No "stuck", wrong-max or "didn't use threads" messages. |
| Extra: tree of depth 0 (single node) | Correct. |
| Extra: depth 20 (about 2M nodes), pools of 1, 4 and 8 threads | Correct max each time. Steal counts were 1, 10 and 68. |
| Extra: sequential baseline on the same depth-20 tree | Correct. 12 ms, versus 31 ms (8 threads), 78 ms (4 threads) and 126 ms (1 thread). One-shot timings with a cold JIT, so only rough. |

Everything below this table comes from reading the code, unless it says otherwise.

## Findings

### 1. Correctness – no issues found
- **Code:** `compute()` starts with `node.get()` and combines it with the left and right results using `Math.max`.
- **Notes:**
  - Null children are handled, so leaves (and the full-tree case) work.
  - Partial trees with only one child also work.
  - The result type is `Integer` and the values are `int`, so there is no overflow or unboxing problem.
  - There is no shared mutable state, so there are no races.
- **Verified by:** code inspection plus the runs above.

### 2. Actual parallelism – OK
- **Code:**
  ```java
  leftTask.fork();
  ... new ParMaxSearcher(right).compute() ...
  leftTask.join();
  ```
- **Notes:**
  - This is the standard fork-one, compute-the-other, join pattern.
  - The left subtree is forked, as the assignment requires.
  - The current thread keeps working on the right subtree instead of waiting.
  - `fork()` is called before the right side is computed, so idle workers can steal the left task.
- **Verified by:** steal count above 1 in the extra runs. `MainTrain`'s check (`getStealCount() > 1`) passed in all 10 runs.
- **Type:** limitation (see finding 3).

### 3. Unnecessary overhead – optional optimization only
- **No sequential cutoff.**
  - Every node, down to the leaves, creates a `ParMaxSearcher` and forks a task. This is about 2^(depth+1) tiny tasks.
  - In my depth-20 run a plain sequential loop (12 ms) was faster than the fork/join version (31 ms on 8 threads). Cold-JIT, one-shot timing, so treat it as an indication.
  - Why it matters: for such cheap per-node work, task creation and scheduling cost more than the work itself.
  - Suggested improvement: below some subtree size, or a fixed depth, switch to a plain recursive method. Depth is easy to pass down. Subtree size is not known without traversal.
  - Type: optimization. The assignment says to search the left subtree in another thread "in each iteration", so removing the fork entirely would arguably break the stated requirement. The cutoff is a trade-off the student should decide, not a defect.
- **Right subtree creates a new task object that is never forked.**
  - `new ParMaxSearcher(right).compute()` calls `compute()` directly, which is fine. A small static helper method would avoid the object allocation.
  - Type: micro-optimization. Minor.
- **Recursion depth.**
  - The right-subtree path recurses on the same thread's stack.
  - A very deep, skewed tree could cause `StackOverflowError`. The assignment describes a full tree generated at a modest depth, so this is not a practical concern here.
  - Type: theoretical limitation. Not needed.

### 4. Compliance with the assignment – OK
- Package is `test`.
- The class extends `RecursiveTask<Integer>` and takes the `BinTree` in its constructor.
- The left subtree is searched through `fork()`, in the fork-join pool.
- It uses no external pool and no forbidden calls. It does not call `BinTree.getMax()`, which would throw because the lecturer's test already used it.
- It finishes well within the 1-second limit (all runs on depth 10 completed without a "stuck" message).

## Conclusion
No required changes. The only meaningful improvement is the optional sequential cutoff in finding 3, which trades some assignment literalness for lower overhead.
