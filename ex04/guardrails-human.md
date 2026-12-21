# Guardrails – Exercise 4: ObservableFuture

## 1. No Busy Waiting

The implementation must not use busy waiting or repeated polling
to detect the completion of the underlying Future. Background
waiting must use an efficient blocking or event-driven mechanism.

## 2. No Thread Leaks

Any background thread created by ObservableFuture must terminate
once its work is completed or the underlying Future fails, is
cancelled, or the waiting operation is interrupted. No background
thread should remain alive unnecessarily.

## 3. Thread-Safe Result Publication

The computed result must be safely published and visible to all
threads accessing it. An appropriate thread-safe mechanism, such
as volatile or AtomicReference, must be used to guarantee memory
visibility.

## 4. Proper Exception Handling

The implementation must explicitly handle interruption, execution
failure, and cancellation of the underlying Future. Exceptions
must not be silently swallowed. When handling InterruptedException,
the thread's interrupt status must be preserved. Error handling
must preserve the original public API.

## 5. No Blocking Operations While Holding Shared Locks

The implementation must not hold locks required by public methods
while waiting for the underlying Future or performing potentially
long-running operations. Synchronization must not cause the
constructor or get() to wait for the computation to complete.

## 6. Race-Free Observer Registration

Observer registration and result completion must be coordinated
in a thread-safe manner. Observers must not miss notifications or
receive duplicate completion notifications due to race conditions.
As an additional behavioral requirement, observers registered
after successful completion must also receive a notification.

## 7. Avoid Unnecessary Thread Creation

The implementation must avoid creating unnecessary background
threads. Additional threads must not be created for individual
get() calls or individual observers.

## 8. No Timing-Based Synchronization

The implementation must not rely on Thread.sleep(), arbitrary
delays, hardcoded execution durations, or assumptions about
thread scheduling to ensure correctness. Synchronization must
depend on actual computation completion or appropriate
concurrency mechanisms.