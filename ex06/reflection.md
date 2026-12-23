# Reflection

## What I expected
I expected the AI solution to use recursive parallelism correctly
and the independent AI review to identify possible improvements.

## What actually happened
Both implementations passed all lecturer tests.
The reviewer found no correctness bugs but identified unnecessary
task objects and possible performance overhead.

## Most important difference
The final solution creates about 50% fewer task objects while
keeping the same number of fork() calls.
However, the performance tests showed no clear improvement
in execution time.

## What I learned
Parallel execution is not always faster than sequential execution.
Task creation and scheduling add overhead.
Reducing object allocation does not necessarily improve execution time.

## What I changed
I replaced the creation of right-subtree task objects with a
recursive helper method.
I kept the original fork-left, compute-right, join approach.

## What I would do next time
I would use independent code reviews and controlled performance
tests before deciding whether an optimization is useful.

## Exercise-specific insightThe most useful review comment was about unnecessary task objects
for right subtrees. I accepted it and verified the reduction
using object counters and additional correctness tests.

I did not implement the sequential cutoff because it could
conflict with the assignment requirements.

I also kept the recursive approach because the stack overflow
limitation only affected very deep trees outside the assignment scope.