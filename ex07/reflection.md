# Reflection

## What I expected
I expected the main challenge to be implementing the chain of actions and passing the result of each function to the next action, especially when the result has a different type.

## What actually happened
The AI gap analysis identified additional cases that needed to be defined before implementation. These included repeated calls to set, late registrations, multiple chains, null values, and exception handling.
The AI-generated implementation was relatively simple and supported the behavior defined in the final specification.

## Most important difference
The most important difference was understanding how the chain is represented. Each MyFuture has its own list of pending actions, and each call to thenDo creates a new future.
Instead of storing an entire chain in one list, each future stores only the actions that depend directly on its value.

## What I learned
I learned how a Function can be wrapped inside a Consumer to apply a function and pass its result to another future. I also learned how references connect different objects and allow an entire chain to execute after a single call to set. 
Another important lesson was that defining the expected behavior before implementation helps avoid unnecessary complexity and unclear assumptions.

## What I changed
I replaced the additional toRun list reference and the creation of a new list with a try-finally block. Since the future can only be set once, pending actions are no longer needed after the execution attempt. The finally block ensures that their references are released even if an exception occurs.
I also made the list reference final, replaced Objects.requireNonNull with explicit null checks, and updated the code comments.

## What I would do next time
I would continue defining the expected behavior before implementing the code. I would also pay particular attention to different event orders, repeated method calls, and exceptional cases.

## Exercise-specific insight
Before asking the AI to implement the code, I clarified several behaviors that were not fully defined in the original exercise:

Repeated set calls: only the first call affects the future.

Late registrations: actions execute immediately if the value is available.

Null values: null is a valid value, but passing null as a function or consumer throws a NullPointerException.

Multiple chains: dependency order is guaranteed within each chain, but not between independent chains.

Exceptions: exceptions propagate to the caller, and remaining independent actions are not guaranteed to execute.

Chains without finallyDo: functions still execute and store their results.

Thread safety: concurrent execution is outside the scope of the implementation.

Leaving these semantics implicit could lead to incorrect assumptions, repeated execution, inconsistent behavior, or unnecessary complexity. Defining them before implementation made the expected behavior clear.
