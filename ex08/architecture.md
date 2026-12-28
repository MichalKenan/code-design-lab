# Exercise 8: Pipe / Stream Architecture

Status: Architect proposal.

Labels used in this document:

- **[R]** Requirement: stated in the assignment or visible in the given files.
- **[D]** Design decision: proposed by the Architect. It can be changed.
- **[A]** Assumption: the assignment does not say. A behavior was chosen.

## 1. Requirements

- [R] `Pipe<E>` is generic and belongs to package `test`.
- [R] Each Pipe has a thread-safe queue of `E` that holds at most 100 elements.
- [R] Each Pipe has one background thread. It is active only when the queue has data. It takes elements one by one and runs a predefined operation on each.
- [R] `add` puts an element in the queue, and waits while the queue is full.
- [R] `filter` passes matching elements to the next Pipe.
- [R] `map` converts `E` to `R` and passes the result to the next Pipe.
- [R] `forEach` consumes each element. It is terminal: nothing can be chained after it.
- [R] `stop` comes from `Stoppable`. It stops this Pipe immediately, and also the Pipes after it.
- [R] After the example chain is defined, exactly 3 threads were added (one per Pipe). After `stop`, all of them have ended.
- [R] The solution is generic: any number of Pipes, any operation order, types, functions and number of elements. Input is random.

## 2. Components

| Component | Kind | Purpose |
|---|---|---|
| `Stoppable` | Given interface, do not change | The `stop` contract |
| `Pipe<E>` | Public class | One stage of the pipeline |
| Closable bounded queue | [D] Small internal generic class | Holds the input of one Pipe |
| Worker thread | [D] One `Thread` owned by each Pipe | Runs the stage |
| Action | [D] The behavior configured by `filter`, `map` or `forEach` | What to do with one element |

```
caller --add--> [Pipe<A>: queue -> worker(action)] --add--> [Pipe<B>: queue -> worker(action)] --> ...
                stop -----------------------------------> stop --------------------------------> ...
```

- Each Pipe has one queue, one worker, at most one action, and at most one next Pipe. The result is a linear chain.
- [D] No central manager, thread pool, `ExecutorService`, timer or helper thread. Extra threads would break the thread count.
- [D] The queue class can be nested inside `Pipe`, so `Pipe.java` stays the only new source.
- Patterns: Pipes and Filters, Active Object (queue plus one worker), and an injected strategy (the action).

## 3. Responsibilities

**Pipe**

- Own its queue and worker.
- Offer `add`, `filter`, `map`, `forEach` and `stop`.
- Accept exactly one operation.
- Create the next Pipe for `filter` and `map`, and keep a reference to it for stop propagation.
- Keep its own lifecycle state (stopped or not).

**Queue**

- Keep FIFO order and the limit of 100.
- Block producers when full and the consumer when empty, without busy waiting.
- Support **close**, which is permanent: it discards waiting elements, wakes **all** blocked producers and the blocked consumer, and rejects later insertions.
- The consumer must be able to tell "here is an element" from "the queue is closed".

**Worker**

- Wait until an action is configured.
- Then repeat: take one element, run the action, until the Pipe is stopped.

**Action**

| Operation | What the action does with one element |
|---|---|
| `filter` | Tests it. If true, adds the same element to the next Pipe. |
| `map` | Converts it and adds the result to the next Pipe. |
| `forEach` | Gives it to the consumer. There is no next Pipe. |

[D] The worker sees only "an action on `E`". It does not need to know which operation it is, so no subclasses or operation-type switch are needed.

## 4. Thread ownership

- [D] **Creation:** the Pipe creates and starts its worker in its constructor. This gives "one thread per Pipe", including a last Pipe that has no operation yet. All fields must be ready before the thread starts.
- [D] **Ownership:** only the owning Pipe starts or interrupts the worker.
- [D] **Waiting for configuration:** the worker blocks until an action is set. It does not take elements before that. The action must be handed over safely between threads, and `stop` must be able to release this wait.
- **Execution:** only this worker runs this Pipe's action. So one action is never run by two threads together, and order is preserved along the chain.
- **Waiting for data:** blocked in the queue. No polling and no `sleep` loops.
- **Termination:** the worker leaves its loop only when the Pipe is stopped (or on a fatal `Error`). When it leaves for any reason, it closes its queue, so producers cannot stay blocked.
- [D] Workers are non-daemon threads, so the JVM does not exit in the middle of processing. The user of a Pipe must call `stop`.

## 5. Queue management

- [D] Capacity is a fixed 100 per Pipe.
- [D] A custom monitor-based (or lock and condition) queue is proposed. A standard `ArrayBlockingQueue` is thread-safe but cannot be closed: an outside thread blocked in `add` on a full queue would stay blocked after `stop`, because `stop` does not know that thread and cannot interrupt it.

| Situation | Behavior |
|---|---|
| Empty, open | Worker waits |
| Full, open | Producer waits. This creates back-pressure up to the original caller. |
| Closed | Blocked threads wake. Insertions are ignored. The consumer gets "closed". |

- [R] `MainTrain1` calls `add` without handling checked exceptions, so `add` must not declare any.
- [D] If a thread is interrupted while waiting in `add`, the element is not inserted, the interrupt status is restored, and `add` returns.

## 6. Generic type flow

| Call on `Pipe<E>` | Parameter | Returns | Next queue type |
|---|---|---|---|
| `add` | `E` | nothing | - |
| `filter` | `Predicate<? super E>` | `Pipe<E>` | `E` |
| `map` (method type `R`) | `Function<? super E, ? extends R>` | `Pipe<R>` | `R` |
| `forEach` | `Consumer<? super E>` | nothing | none |

- [D] Use the standard `java.util.function` interfaces.
- Each Pipe stores elements of one type only. `map` is the only place where the type changes.
- No raw types or unchecked casts should be needed.
- Example: `Pipe<String>`, then `filter` gives `Pipe<String>`, then `map` to length gives `Pipe<Integer>`, then `forEach`.

## 7. Chaining and configuration

- `filter` and `map` create a new Pipe (with its own queue and worker), link it as the next Pipe, set the action of the current Pipe, and return the new Pipe.
- `forEach` only sets the action.
- The link must be in place before the worker can run the action.
- [A] A Pipe can be configured only once. A second `filter`, `map` or `forEach` on the same Pipe throws `IllegalStateException`. Branching is not supported.
- [A] Configuring a stopped Pipe also throws `IllegalStateException`, so no new thread is created after `stop`.
- [D] Configuration and `stop` are synchronized with each other. Otherwise a `filter` running at the same time as `stop` could create a child that nobody stops. This lock is never held while waiting on a queue.
- [A] `add` is allowed before configuration. Up to 100 elements wait in the queue. The next `add` blocks until another thread configures or stops the Pipe.

## 8. Stop propagation

`stop` on a Pipe does the following, in order:

1. Mark the Pipe as stopped.
2. Close its queue. This wakes its worker if it waits for data, and every producer (the previous worker or an outside thread) that waits for space.
3. Interrupt its worker. This releases a wait for configuration, a wait for space in the next queue, or an interruptible wait inside a user function.
4. Call `stop` on the next Pipe, if there is one. This repeats down the chain.

Rules:

- [D] `stop` is idempotent and safe to call from any thread, including a worker (for example, from inside `forEach`).
- [D] `stop` does **not** wait for workers to end. This avoids self-join deadlocks and hanging on a slow user function. Threads end shortly after.
- [D] After a user function returns, the worker checks the stopped state before forwarding the result or taking more data. It must not rely only on the interrupt, because user code can swallow it.
- [D] An interrupt on a Pipe that is not stopped (caused by user code) must not end the worker.
- [R] Stop goes downstream only. Stopping the first Pipe stops all of them.
- [A] Stopping a middle Pipe leaves earlier Pipes running. What they forward to the closed queue is silently dropped, and they do not block.
- [A] "Immediately" means queued elements are discarded. An element already being processed may still finish.

## 9. Behavior choices for unclear cases

| Case | Proposed behavior [A] | Alternative |
|---|---|---|
| `add` after `stop` | Silently ignored | Throw an exception |
| `add(null)`, or `map` returns null | `NullPointerException` from `add`; inside a worker it is handled like any function failure | Allow null elements |
| A user function throws a `RuntimeException` | Report it, skip the element, keep the worker running | Stop the whole chain |
| `stop` returns | Workers may still be ending | Wait (join) for them, except the calling thread |
| Pipe with no operation | Has a thread, holds data, processes nothing | Start the thread only when an operation is set |

## 10. Concurrency risks

| Risk | Handling |
|---|---|
| Producer blocked forever on a full queue after `stop` | Closable queue wakes all waiters |
| Worker blocked on an empty or full queue during `stop` | Queue close and interrupt |
| Worker reads the action or next Pipe before it is safely published | Synchronized handover |
| `stop` racing with `filter` or `map` leaks a thread | Shared lifecycle lock |
| Lost wake-up or spurious wake-up in the queue | Re-check the condition after every wake; wake all waiters on close |
| User function never returns and ignores interrupts | Cannot be forced to stop. Accepted limit. |
| User function calls `add` on its own or an earlier Pipe | Can deadlock when queues are full. Not supported. |
| Caller reads shared results (like `sum[0]`) with no synchronization | Visibility is not guaranteed by Java. The test relies on `sleep`. The Pipe gives no "finished" signal. |

## 11. Open decisions for review

1. Should `stop` wait for the workers to end?
2. Should a failing user function skip the element or stop the chain?
3. Should `add` after `stop`, and a second operation on one Pipe, behave as proposed?
4. Is a custom closable queue justified, or is `ArrayBlockingQueue` enough if only workers and one non-blocked caller use the Pipe?
5. Should the worker start in the constructor, or only when an operation is set?

## 12. Points to verify after implementation

- The example chain adds exactly 3 threads and gives a sum of 8.
- After `stop` on the first Pipe, the thread count returns to the start value.
- More than 100 elements with a slow consumer: nothing is lost and order is kept.
- `stop` while queues are full and producers are blocked: everything is released.
- `stop` on an unconfigured Pipe, `stop` called twice, and `stop` from inside `forEach`.
- Chains of different lengths, orders and types.
