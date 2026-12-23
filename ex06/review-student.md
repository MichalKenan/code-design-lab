# Student Review

| Finding | Decision | Reason and action |
|---|---|---|
| Correctness | Accept | The implementation correctly finds the maximum value and handles leaves. No changes are needed. |
| Actual parallelism | Accept | Forking the left subtree and computing the right subtree before joining allows parallel execution. I will keep this approach. |
| No sequential cutoff | Partially accept | A cutoff could reduce overhead, but it may conflict with the assignment requirements. I will not implement it. |
| Unnecessary right-subtree task objects | Accept | The right subtree is computed directly, so a task object is unnecessary. I will use a recursive helper method instead. |
| Stack overflow risk | Partially accept | Deep recursion can cause stack overflow, but this is not a practical issue for the trees in this assignment. No changes are needed. |
| Compliance | Accept | The implementation follows the assignment requirements and preserves the required API. |

## Final design decision

I will keep the original Fork/Join approach and introduce a
recursive helper method to avoid creating unnecessary task
objects for right subtrees.

The performance measurements suggest that task management
adds overhead, but more testing is needed to draw reliable
performance conclusions.