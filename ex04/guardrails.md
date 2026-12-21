# Final Guardrails – Exercise 4: ObservableFuture

## 1. No Busy Waiting

The implementation must not use busy waiting or repeated polling
to detect the completion of the underlying Future. Background
waiting must use an efficient blocking or event-driven mechanism.

## 2. No Thread Leaks

Any background waiter must terminate after the underlying Future
completes successfully, fails, or is cancelled, or when its waiting
operation is interrupted, once any required completion processing
finishes. Background waiting must not prevent JVM shutdown.

## 3. Thread-Safe Result Publication

The computed result must be safely published and visible to all
threads accessing it through get(). The result must be stored
before any completion notification is delivered, ensuring that
observers can retrieve the correct value when notified.

## 4. Proper Exception Handling

The implementation must explicitly handle InterruptedException,
ExecutionException, and CancellationException from the underlying
Future. Handling InterruptedException must preserve the thread's
interrupt status and terminate the waiting operation. If the
computation fails or is cancelled, get() must continue returning
null, and no successful completion notification must be sent.
Logging is optional.

## 5. Safe Lock Management

The implementation must not hold shared locks while waiting for
the underlying Future or executing observer callbacks. Locks must
be restricted to short critical sections and must not cause the
constructor or get() to wait for completion.

## 6. Race-Free Observer Registration

Observer registration and successful computation completion must
be coordinated to prevent missed or duplicate completion
notifications due to race conditions.

Additional behavioral requirement: An observer registered after
successful computation completion must also receive a completion
notification.

## 7. Avoid Unnecessary Thread Creation

Each ObservableFuture instance must use at most one background
waiting task. The implementation must not create additional
threads or waiting tasks for individual get() calls or individual
observers. The choice of thread management mechanism is left to
the implementation.

## 8. No Timing-Based Synchronization

The implementation must not rely on Thread.sleep(), arbitrary
delays, hardcoded execution durations, or assumptions about
thread scheduling to ensure correctness. Synchronization must
depend on actual computation completion or appropriate
concurrency mechanisms.

## 9. Preserve the Original API

The implementation must preserve the test package, the Observable
base class, the constructor accepting a Future, and the public
get() method. It must remain compatible with the lecturer's
unmodified test file.