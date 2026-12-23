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
