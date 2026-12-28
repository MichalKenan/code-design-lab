# Final Architecture

## 1. Components and Responsibilities

Each Pipe represents one stage in a linear processing pipeline and owns:

- An ArrayBlockingQueue<E> with a capacity of 100.
- One worker thread.
- A volatile Consumer<E> representing its operation.
- A volatile boolean stopped flag.
- A Pipe<?> reference to the next Pipe.

Pipe implements the given Stoppable interface. No additional threads, custom queues or thread pools are needed.

## 2. Thread Ownership

Each Pipe creates and starts its worker in the constructor, after initializing its fields.

The worker repeatedly takes an element from its queue and executes the configured Consumer until the Pipe is stopped.

Only the owning worker executes its operation. Elements are processed sequentially, without busy waiting.

The workers are non-daemon threads.

## 3. Queue Management

The queue preserves FIFO order.

- Add uses blocking put when the queue is full.
- The worker uses blocking take when the queue is empty.
- Add checks the stopped flag before inserting an element.
- If add is interrupted, it restores the interrupt status and returns without retrying.

No separate mechanism for waiting for configuration is needed.

## 4. Generic Type Flow

| Method | Parameter | Return type |
|---|---|---|
| add | E | void |
| filter | Predicate<E> | Pipe<E> |
| map | Function<E, R> | Pipe<R> |
| forEach | Consumer<E> | void |
| stop | None | void |

R is a method-level generic type.

Use typed local references to forward elements to the next Pipe. The Pipe<?> field is used for stop propagation.

No raw types or unchecked casts are needed.

## 5. Chaining

Each Pipe supports exactly one operation.

- Filter creates the next Pipe and forwards elements that satisfy the Predicate.
- Map creates the next Pipe and forwards the result of the Function.
- ForEach configures the Consumer without creating another Pipe.

Filter and map store the next Pipe reference before publishing the current operation and return the newly created Pipe.

## 6. Stop Propagation

Stop performs the following actions in order:

1. Set the stopped flag to true.
2. Clear the queue to release a blocked producer.
3. Interrupt the owning worker.
4. Call stop on the next Pipe, if one exists.

Stop does not use join or wait for worker termination.

The worker checks the stopped flag before processing another element. An operation already running may finish.

An interrupt alone does not terminate a worker unless its Pipe is stopped.

Stopping any Pipe stops only that Pipe and its downstream Pipes.

## 7. Behavior Decisions

- Add after stop silently ignores the element.
- Repeated configuration or configuration after stop throws IllegalStateException before creating another Pipe.
- Null elements are rejected by ArrayBlockingQueue.
- RuntimeException during element processing is caught, the failed element is skipped, and processing continues.
- Repeated stop calls are allowed.

## 8. Assumptions and Limitations

- Each Pipe has a single producer.
- The entire pipeline is configured before adding data.
- Configuration and stop are performed sequentially by the main thread. The main thread may stop any Pipe in the chain.
- User functions terminate within finite time.
- Circular data flow is not supported.
- An element may remain in the queue if add and stop overlap.
- Synchronization of external shared variables is the caller's responsibility.