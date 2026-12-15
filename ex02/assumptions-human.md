# Assumptions (Human)

The exercise defines the main operations of `MyStringBuilder`, but leaves some aspects of their behavior open to interpretation. This document records the questions identified and the decisions chosen for the specification.

## Fluent operations and object state

**Question:** Do the fluent operations modify the existing builder or return a new builder?

**Decision:** `append`, `reverse`, and `apply` modify the existing `MyStringBuilder` instance and return that same instance. This allows operations to be chained while also allowing them to be called separately.

`toString` returns a `String` representing the current contents.

## `append`

**Question:** What should happen when the input is `null` or an empty string?

**Decisions:**

- If the input is `null`, `append` throws `NullPointerException` and leaves the builder unchanged.
- If the input is an empty string, `append` leaves the contents unchanged and returns the same builder.

## `reverse`

**Question:** What should happen when the builder is empty or contains only one character?

**Decision:** The contents remain unchanged, and `reverse` returns the same builder.

## `apply`

**Question:** What kind of operation does `apply` receive?

**Decision:** apply will receive a `UnaryOperator<Character>`. This is a function that takes one character and returns one character. The exercise file already imports UnaryOperator.

**Question:** In what order and how many times is the operation applied?

**Decision:** The operation is applied once to each character, from the beginning of the list to the end. If the builder is empty and the operation is valid, it is not invoked, and `apply` returns the same builder.

**Question:** What happens if the supplied operation is `null`?

**Decision:** `apply` throws `NullPointerException`, even if the builder is empty. Its contents remain unchanged.

**Question:** What happens if the operation returns `null` for a character?

**Decision:** `apply` stops processing, throws `NullPointerException`, and leaves the builder's contents as they were before the call. Characters after the one that produced `null` are not processed.

**Question:** What happens if the operation itself throws an exception?

**Decision:** `apply` stops processing, propagates the exception, and leaves the builder's contents as they were before the call. Characters after the one that caused the exception are not processed.

The unchanged-content decisions assume that the supplied operation does not itself modify the same builder. They do not undo external side effects performed by the operation.

## `toString`

**Question:** Does calling `toString` change the builder, and what does it return when the builder is empty?

**Decision:** `toString` returns a string containing the current characters without modifying or clearing the character list. For an empty builder, it returns an empty string (`""`).