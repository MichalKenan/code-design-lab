# AI Use

## Tool / Model
Claude Code (VS Code extension), model Claude Sonnet 5.5 (`claude-sonnet-5-5`).

## Role
Developer (Model/Agent A, implementation only; no code review).

## Main prompt(s)
"Act as a Java Developer specializing in concurrent programming. Implement Exercise 6 (Fork/Join Pool) following the original assignment and the Independent AI Review workflow. Implement `ParMaxSearcher` using `RecursiveTask<Integer>`, keep the package and API required by `MainTrain`, use Fork/Join for recursive parallel execution, keep it simple and readable, add short comments. Compile, run the lecturer's `MainTrain` unmodified, and report exact results. Modify only `ParMaxSearcher.java` and `ai-use.md`. Do not review the code."

## Inputs provided
- Original assignment (exercise 6 text) and the general course guidelines (PDFs).
- Repository files read:
  - `ex06/ai-implementation/src/test/BinTree.java`
  - `ex06/ai-implementation/src/test/ParMaxSearcher.java` (skeleton)
  - `ex06/ai-implementation/src/test/MainTrain.java`
  - `ex06/ai-use.md` (empty template, read before filling it in)

## Context
Fresh context: yes

## Notes
**Implementation summary**
- `ParMaxSearcher extends RecursiveTask<Integer>` with a constructor `ParMaxSearcher(BinTree node)` (required by `MainTrain`).
- `compute()` starts with the node's own value. It forks a new task for the left child, computes the right child in the current thread by calling `compute()` directly, then joins the left task. The result is the maximum of the three values.
- A null child is skipped, so it works for leaves and for any tree shape.

**Compilation and test results**
- Compiled with `javac` (OpenJDK 21.0.13), no errors or warnings. Output went to the scratchpad outside the repository.
- Ran the original, unmodified `MainTrain` 10 times. Every run printed only `done`. No penalty message appeared in any run (no "-35" or "-30").
- Test run only once per execution on a random tree of depth 10 (2047 nodes), so it is a small sample.

**Known limitations and assumptions**
- Assumes the tree is acyclic and finite (as in the assignment).
- Recursion depth equals the tree depth, so a very deep, unbalanced tree could overflow the stack. Not an issue for the test (depth 10).
- Every node creates a task, with no sequential cutoff. This is simple, but adds overhead for small subtrees.
- The `getStealCount() > 1` check depends on thread scheduling. It passed in all 10 runs, but it is not guaranteed by the code.

---

# AI Use – Reviewer Stage (Independent AI Review)

## Tool / Model
Claude Code (VS Code extension), model Claude Sonnet 5.5 (`claude-sonnet-5-5`).

## Role
Independent Reviewer (Model/Agent B). Review only; no implementation and no changes to Java files.

## Main prompt(s)
"Act as an independent Java concurrency Reviewer (Model/Agent B) for Exercise 6. Review the existing AI implementation independently. Read the original Exercise 6 requirements and the general course guidelines. Read only `ParMaxSearcher.java`, `BinTree.java` and `MainTrain.java`. Focus on four areas: correctness, actual parallelism, unnecessary overhead, and compliance with the assignment. For each meaningful finding give: category, relevant code, description, why it matters, suggested improvement. Distinguish real correctness problems from optimizations, limitations and optional improvements. Do not invent problems. You may compile and run the lecturer's test or extra tests, and must separate actual test results from code-inspection conclusions. Save the review in `ex06/review-ai.md`. Modify only that file. Do not read `ai-use.md`, `review-student.md`, `reflection.md`, `final/` or previous exercises. Do not implement an improved solution. Do not commit or push."

## Inputs provided
- Original assignment (exercise 6 text) and the general course guidelines (PDFs).
- Repository files read:
  - `ex06/ai-implementation/src/test/ParMaxSearcher.java`
  - `ex06/ai-implementation/src/test/BinTree.java`
  - `ex06/ai-implementation/src/test/MainTrain.java`
- Output file written: `ex06/review-ai.md`.

## Context
Fresh context: yes

## Review categories
1. Correctness
2. Actual parallelism
3. Unnecessary overhead
4. Compliance with the assignment requirements

## Notes
The full review is saved in `ex06/review-ai.md`.

**Main findings (based on code inspection)**
- Correctness: no bugs found. Null children are handled and there is no shared mutable state.
- Parallelism: uses the standard fork-left, compute-right, join pattern, so the left subtree can run on another pool thread.
- Overhead: no sequential cutoff, so every node becomes a task. This is an optional optimization, not a defect. Removing the fork entirely could conflict with the assignment wording. Creating an object for the right subtree is a minor micro-optimization.
- Compliance: package `test`, extends `RecursiveTask<Integer>`, uses fork/join, no external pool, does not call `BinTree.getMax()`. No issues found.
- Recommendation: no required changes.

**Actual compilation and test results**
Copies of the three files were compiled in a scratch folder outside the repository (OpenJDK 21.0.13, 8 cores). No repository file was changed.
- The lecturer's unmodified `MainTrain` was run 10 times. All 10 runs printed only `done`, with no penalty messages.
- An extra test class (scratch folder only) was run once:
  - Depth-0 tree: correct result.
  - Depth-20 tree (about 2M nodes) with pools of 1, 4 and 8 threads: correct max every time. Steal counts were 1, 10 and 68.
  - Timing on the depth-20 tree: sequential 12 ms, fork/join 126 ms (1 thread), 78 ms (4 threads), 31 ms (8 threads).

**Known limitations of the review**
- The timings are single, cold-JIT runs, so they are only a rough indication. They were not a proper benchmark.
- The claim that overhead is high rests on those timings and on code reading. No cutoff version was implemented or measured.
- The `MainTrain` tests used a depth-10 tree only. Larger or unbalanced trees were not tested, except the depth-20 full tree and the depth-0 tree.
- The stack-overflow risk on a very deep skewed tree is from code reasoning only and was not tested.
- Parallelism was judged by steal counts and the structure of the code. Thread-level behavior was not profiled.
- The reviewer is a Claude model, the same model family as the one that implemented the code. In this run Developer and Reviewer were separate contexts, not different models.
