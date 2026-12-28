# Architecture Review

## 1. Accepted Design

The proposed architecture is mostly suitable for the exercise. I agree with the following decisions:

- Each Pipe owns one bounded queue and one worker thread.
- The worker starts in the constructor.
- Each Pipe has one operation represented by a Consumer.
- Filter and map create and return the next Pipe.
- ForEach is a terminal operation.
- Stop propagates to all downstream Pipes.
- No busy waiting, extra threads or thread pools are needed.

## 2. Queue Management

I prefer using Java's ArrayBlockingQueue with a capacity of 100 instead of implementing a custom closable queue.

It already provides thread safety, FIFO order and blocking put and take operations. This also follows the lecturer's implementation and avoids unnecessary complexity.

To release a producer blocked on a full queue during stop, the queue will be cleared. Add will check the stopped flag before inserting an element.

## 3. Thread Management and Configuration

There is no need for a separate mechanism that waits for an operation to be configured. I assume that the entire pipeline is configured before adding data.

Configuration and stop are performed sequentially by a single main thread. Therefore, additional synchronization between these operations is unnecessary.

Both the stopped flag and the Consumer reference will be volatile to ensure visibility between threads.

## 4. Generic Type Flow

I prefer simpler generic interfaces:

- Predicate<E> for filter.
- Function<E, R> for map.
- Consumer<E> for forEach.
- Pipe<?> for the next Pipe reference.

These are sufficient for the exercise and avoid unnecessary complexity while preserving type safety.

## 5. Stop Behavior

Stop will mark the Pipe as stopped, clear its queue, interrupt its worker and recursively stop the next Pipe.

There is no need to use join or wait for the workers to terminate.

An operation that is already running may finish. Additional stop checks inside filter and map are unnecessary.

Stopping a middle Pipe does not stop earlier Pipes.

## 6. Behavior Decisions

- Add after stop silently ignores the element.
- Configuring a Pipe twice or after stop throws IllegalStateException.
- Null elements are rejected by ArrayBlockingQueue.
- If a user function throws a RuntimeException, the worker skips the failed element and continues.
- Calling stop more than once is allowed.
- If add is interrupted, it restores the interrupt status and returns.

## 7. Assumptions and Limitations

- Each Pipe has a single producer.
- The pipeline is fully configured before data is added.
- Configuration and stop are performed by the main thread.
- User functions terminate within finite time.
- Circular data flow is not supported.
- An element may remain in the queue if add and stop overlap.
- Synchronization of external shared variables is the caller's responsibility.

## 8. Testing

The implementation should be tested using the lecturer's original test and additional tests covering:

- Different pipeline lengths, operations and data types.
- Full queues, blocking behavior and FIFO order.
- Stopping the first or a middle Pipe while queues are full.
- Repeated stop calls and stopping an unconfigured Pipe.
- Adding or configuring a Pipe after stop.
- Repeated configuration, null elements and failing user functions.

## Conclusion

The original architecture provides a good foundation, but some mechanisms are more complex than necessary. The revised design should follow the lecturer's implementation as closely as possible while addressing relevant concurrency risks.