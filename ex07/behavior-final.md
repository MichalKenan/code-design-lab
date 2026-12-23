# MyFuture – Final Behavior Specification

## 1. Basic Behavior

- A new MyFuture starts without a value.
- `set` provides a value and returns nothing.
- `thenDo` registers a function and returns a new MyFuture that represents the result of that function.
- The function can return a different type from its input type.
- `finallyDo` registers a consumer and returns nothing.
- If the value is not available yet, the registered actions wait for it without blocking the calling thread.
- When a value becomes available, the registered actions are executed.
- Each action in a chain receives the result of the previous action.
- All registered actions must finish before `set` completes successfully.

## 2. Event Ordering

- If `thenDo` or `finallyDo` is called before `set`, the action waits until the value becomes available.
- If `thenDo` or `finallyDo` is called after the value becomes available, the action is executed immediately, before the method returns.
- Actions can be registered both before and after the value becomes available.
- Calling `set` without any registered actions is valid. The value is stored for future registrations.
- If a value never becomes available, the registered actions are not executed. The calling thread is not blocked.

## 3. Repeated Set Calls

- Only the first call to `set` affects the MyFuture.
- Additional calls to `set` are ignored.
- Once a value is set, it cannot be changed.
- Each registered action is executed exactly once when its value becomes available, assuming normal sequential execution.

## 4. Multiple Chains and Registrations

- Multiple actions can be registered on the same MyFuture.
- Each call to `thenDo` creates a separate MyFuture.
- Independent chains receive the value of the MyFuture on which they were registered.
- Actions within a chain are executed in dependency order.
- The execution order between independent chains is not guaranteed.
- Multiple consumers can be registered on the same MyFuture.
- Each registration is independent, even if the same function or consumer is registered more than once.
- Calling `finallyDo` does not prevent additional actions from being registered on the same MyFuture.

## 5. Chains Without finallyDo

- A chain does not need to end with `finallyDo`.
- Registered functions are executed when their values become available, even if no consumer is registered.
- The result of each function is stored in its corresponding MyFuture and is available for later registrations.

## 6. Null Values

- `null` is a valid value.
- Calling `set(null)` completes the MyFuture.
- A function registered with `thenDo` can return `null`.
- A null result is passed to the next action normally.
- A MyFuture completed with `null` is different from a MyFuture that has not received a value yet.

## 7. Exception Handling

- If an action throws an exception, the exception propagates to the caller of the method that triggered the action.
- The remaining downstream actions in the failed chain are not executed.
- Execution of other independent actions after an exception is not guaranteed.
- No special exception storage or recovery mechanism is required.

## 8. Invalid Callbacks

- Passing `null` as a function to `thenDo` is invalid.
- Passing `null` as a consumer to `finallyDo` is invalid.
- Both cases immediately throw a NullPointerException, even if the value is not available yet.

## 9. Thread Safety and Execution

- The implementation is intended for sequential use.
- Actions are executed synchronously without creating new threads or using an executor.
- Thread safety and concurrent calls from multiple threads are outside the scope of this exercise.
- Reentrant calls on the same MyFuture from within a registered action are outside the scope of this exercise.

## 10. API Scope

- The public API is limited to `set`, `thenDo`, and `finallyDo`.
- Additional CompletableFuture features, such as blocking retrieval, cancellation, timeouts, combining futures, error handlers, and asynchronous execution, are outside the scope of this exercise.

## 11. Decisions Following the AI Gap Analysis

### Accepted Suggestions

- Support chains without `finallyDo`.
- Allow `set` without registered actions.
- Allow actions to remain pending without blocking when no value is provided.
- Treat repeated registrations of the same function or consumer as independent registrations.
- Allow additional registrations after `finallyDo`.
- Keep reentrant calls outside the scope of the exercise.
- Limit the public API to the three required methods.

### Partially Accepted Suggestions

- Guarantee exactly-once execution for each registration during normal sequential execution, but not during concurrent execution.

### Rejected Suggestions

- Guarantee a specific execution order between independent chains. Only the dependency order within each chain is guaranteed.
- Require thread safety for concurrent calls. This would introduce unnecessary complexity and is not explicitly required by the assignment.

All other behavioral decisions from the initial specification remain unchanged.