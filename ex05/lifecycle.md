# Lifecycle – Exercise 5

## States

- OPEN: The object accepts and executes tasks.
- CLOSING: New tasks are no longer accepted, but previously
  accepted tasks must finish.
- CLOSED: All accepted work has finished and the worker
  has terminated.

## Events and Expected Behavior

| State | Event | Expected Behavior |
|---|---|---|
| Initial | Object creation | Initialize the object and enter OPEN. |
| OPEN | Task submission | Accept the task for background execution. |
| OPEN | Pending tasks | Execute tasks sequentially using one worker at a time, in queue order. |
| OPEN | Empty queue | Wait efficiently without busy waiting. |
| OPEN / CLOSING | Task completion | Continue processing previously accepted tasks. |
| OPEN / CLOSING | Task failure | Handle the failure without losing other accepted tasks. |
| OPEN | close() | Enter CLOSING and stop accepting new tasks. |
| CLOSING | Pending tasks | Complete all previously accepted tasks. |
| CLOSING / CLOSED | Task submission | Reject the new task. |
| CLOSING | All accepted work completed and worker terminated | Enter CLOSED. |
| CLOSING / CLOSED | Repeated close() | Do not start another shutdown process. |

## Concurrency and Failure Handling

- Task execution must take place on a background worker,
  not on the calling thread.
- Shared state and task queue access must be thread-safe.
- Task submission and shutdown must be coordinated to
  prevent race conditions and lost tasks.
- A RuntimeException from a Runnable must not terminate
  the Active Object worker or prevent subsequent tasks
  from being executed.
- Interrupt handling must not cause accepted tasks to
  be lost or leave the worker alive unnecessarily.
- Shutdown must not leak threads or rely on arbitrary delays.

## API Behavior

- Q1a must preserve the standard behavior of Future and
  ExecutorService, including result delivery, exception
  propagation, task rejection and shutdown.

- Q1b must use a single dedicated worker and must not use
  ExecutorService or any existing thread pool.

- Q1b must silently reject tasks submitted after shutdown begins.

- An external call to Q1b.close() must return after all
  accepted tasks finish and the worker terminates.
  The worker must not wait for its own termination.

- Preserve the original package, API and compatibility
  with the lecturer's unmodified tests.