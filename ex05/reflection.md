# Reflection

## What I expected
I expected the main challenge to be managing the worker thread,
executing tasks in order, and closing it correctly.

## What actually happened
Defining failure modes and lifecycle behavior helped the AI produce
a solution that handled concurrency and shutdown correctly in the
tested scenarios. Both lecturer tests and the additional correctness
tests passed.

## Most important difference
The main difference between the AI and final solutions is exception
handling. The final solution catches RuntimeException instead of
Throwable to avoid hiding serious system errors.

## What I learned
A thread-safe queue alone does not prevent race conditions.
Related operations, such as checking the object state and adding
a task, must be synchronized together.

## What I changed
- Replaced Throwable with RuntimeException.
- Removed unnecessary null handling.
- Simplified the documentation and implementation.
- Kept the original implementation of Part A.

## What I would do next time
I would define failure modes and lifecycle behavior before writing
concurrent code and test shutdown-related scenarios early.

## Exercise-specific insight
A failure mode that was not obvious to me at first was that a task
could be added between checking the open flag and closing the object.

This affected the design because push() and close() must use the
same lock to prevent accepted tasks from being lost.

### Static lifecycle verification

| Lifecycle requirement | Static verification | Status |
|---|---|---|
| Object creation and background execution | The constructors initialize the executor or worker. | Met |
| Sequential FIFO execution | A single worker processes queued tasks in order. | Met |
| No busy waiting | queue.take() blocks when the queue is empty. | Met |
| Safe submission and shutdown | push() and close() use the same lock. | Met |
| Completion of accepted tasks | STOP is placed after all accepted tasks. | Met |
| Rejection after shutdown | The open flag prevents new task submission. | Met |
| Task failure handling | RuntimeException is caught without stopping the worker. | Met |
| Interrupt handling | The worker continues, and close() restores the caller's interrupt flag. | Met |
| Repeated shutdown | The open flag prevents adding STOP twice. | Met |
| Safe worker termination | join() is outside the lock, and self-join is prevented. | Met |
| Part A Future behavior | ExecutorService handles results, exceptions and shutdown. | Met |