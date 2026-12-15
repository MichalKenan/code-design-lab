# Reflection

## What I expected
I expected a clear specification to help the AI understand how to implement the exercise. I also expected the AI to follow the fluent API requirement and handle the edge cases described in the specification.

## What actually happened
The AI implemented MyStringBuilder using the specification and the provided starting file. The implementation passed the supplied MainTrain test. Additional tests also passed, including tests for empty inputs, null values, method chaining, and errors during apply.

The specification was clear enough for the AI to implement the behavior I wanted. It also helped me check the code against specific decisions instead of checking only the example output.

## Most important difference
The most important difference was in the apply method. The AI implementation created a copy of the original character list and used another list to store the results.

In the final version, I kept the separate list for the results, but removed the copy of the original list. The method reads the original characters without changing them and updates the builder only after all operations succeed. This makes the code simpler and uses one less temporary list.

## What I learned
I learned that a specification needs to describe more than the usual successful case. It should also explain what happens with empty inputs, null values, and errors.

I also learned that different implementations can follow the same specification. Comparing them helped me find a simpler way to implement apply while keeping the required behavior.

## What I changed
I based the final version on the AI implementation and changed how apply reads the original characters. It now reads them directly from the builder instead of first copying them to another list.

I kept the temporary list for the results. This ensures that the builder's contents are updated only after the operation succeeds for every character.

## What I would do next time
Next time, I would identify unclear requirements and edge cases before writing the specification. I would also think about the trade-offs between different implementation choices, such as simplicity and memory usage.

After receiving an implementation, I would compare it with the specification and test both normal behavior and failure cases before creating the final version.

## Exercise-specific insight
One important decision in the specification was that apply must leave the builder unchanged if the operation returns null or throws an exception. This decision affected the implementation: the results are stored in a temporary list and are added to the builder only after all characters are processed successfully.

If this behavior had not been specified, an implementation could update each character immediately. If an error then occurred in the middle, the builder could be left with only some characters changed.

The approach of processing items in a temporary collection before updating the original data can also be reused when partial changes are undesirable.
