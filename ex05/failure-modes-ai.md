# Failure Modes – AI

Additional failure modes, not covered in failure-modes-human.md.

## 1. Worker Thread Dies on a Task Exception

If a Runnable throws an unchecked exception, it may escape the
worker loop and kill the worker thread. The remaining queued tasks
are never executed, and later calls to push() are accepted but
never run.

**Impact:** Silent loss of tasks and a dead Active Object that still
looks open. One bad task breaks all other tasks.

## 2. Wrong Handling of InterruptedException in the Worker

The worker blocks on the queue and may be interrupted. If the
exception is swallowed, the worker may ignore a shutdown request and
keep running. If it exits at once, it may drop tasks that are still
queued.

**Impact:** Either a thread leak or lost tasks, depending on how
the interrupt is handled. Shutdown becomes unreliable.

## 3. Unsafe Shared State and Missing Visibility

The queue, the "closed" flag and the worker state are used by both
the caller threads and the worker thread. If the flag is a plain
field, the worker may not see the update from close(). Tasks must
also run strictly one after another, in the order they were pushed.

**Impact:** Worker may never stop, tasks may run late or out of
order, and tests that read shared results (like the sum in
MainTrain1b) may see stale values.

## 4. Future Never Completes or Hides Failures

If the Callable in threadIt() fails, or the executor is closed
before the task runs, the returned Future may never complete or may
lose the error. A caller waiting on get() could block forever.
The Q1a close() also only shuts down the executor and does not wait
for running tasks to finish.

**Impact:** Callers may hang, or get no useful error. Pending work
may be cut short or left unfinished at shutdown.
