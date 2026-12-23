# MyFuture – Expected Behavior

## 1. Basic Behavior

- A new MyFuture starts without a value.
- thenDo registers a function and returns a new MyFuture that represents the result of that function.
- finallyDo registers a consumer and does not return a new MyFuture.
- If the value is not available yet, the registered actions wait for it without blocking the calling thread.
- When set is called, the registered actions are executed.
- Each action in a chain receives the result of the previous action.
- The registered chain finishes before set returns, unless an exception occurs.

## 2. Event Ordering

- If thenDo or finallyDo is called before set, the action waits until the value becomes available.
- If thenDo or finallyDo is called after set, the action is executed immediately using the stored value.
- Actions can be registered both before and after the value becomes available.

## 3. Repeated Set Calls

- Only the first call to set affects the MyFuture.
- Additional calls to set are ignored.
- Once a value is set, it cannot be changed.
- Each registered action is executed only once during normal execution.

## 4. Multiple Chains

- Multiple actions can be registered on the same MyFuture.
- Each call to thenDo creates a separate MyFuture.
- Independent chains receive the value of the MyFuture on which they were registered.
- Actions within a chain are executed in dependency order.
- The execution order between independent chains is not guaranteed.
- Multiple consumers can be registered on the same MyFuture.

## 5. Null Values

- null is a valid value.
- Calling set(null) completes the MyFuture.
- A function registered with thenDo can return null.
- A null result is passed to the next action normally.
- A MyFuture completed with null is different from a MyFuture that has not received a value yet.

## 6. Exception Handling

- If an action throws an exception, the exception propagates to the caller of the method that triggered the action.
- The remaining actions in the failed chain are not executed.
- Execution of other independent actions after an exception is not guaranteed.
- No special exception storage or recovery mechanism is required.

## 7. Thread Safety and Scope

- The implementation is intended for sequential use.
- Concurrent calls from multiple threads are outside the scope of this exercise.
- Actions are executed synchronously without creating new threads or using an executor.

## 8. Invalid Callbacks

- Passing null as a function to thenDo is invalid.
- Passing null as a consumer to finallyDo is invalid.
- Both cases immediately throw a NullPointerException, even if the value is not available yet.