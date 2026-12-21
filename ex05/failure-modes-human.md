# Failure Modes – Human

## 1. Loss of Pending Tasks During Shutdown

A naive implementation may terminate the worker thread immediately
when close() is called. As a result, previously accepted tasks
that are still waiting in the queue may never be executed.

## 2. Worker Thread Remains Alive After Shutdown

If the worker is blocked while waiting for a task, simply marking
the object as closed may not terminate it. The worker may remain
alive indefinitely, causing a thread leak.

## 3. Race Condition Between Task Submission and Shutdown

If checking whether the object is open and adding a task are
not properly coordinated, close() may occur between them.
A task may be accepted after shutdown and never be executed.

## 4. Incorrect Asynchronous Task Execution

A naive implementation may execute a Callable or Runnable
directly on the calling thread instead of a background worker.
This may block the caller and violate the asynchronous
execution requirement.