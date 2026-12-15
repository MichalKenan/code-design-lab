# Specification

## Purpose

Implement `MyStringBuilder`, a Java class that stores characters and supports adding, reversing, and changing them.

The class must support fluent programming: `append`, `reverse`, and `apply` can be chained in any order. Each of these methods modifies and returns the same builder instance.

## General requirements

- The class must be in `package test`.
- Use the provided `MyStringBuilder.java` file as a starting point.
- Do not change the field or constructors in the section marked `DO NOT Change`.
- Do not use Java's existing `StringBuilder` or `StringBuffer` classes.
- You may add imports, private helper methods, or private fields outside the protected section if needed.
- Additional public methods or constructors are not required.

## `append`

```java
public MyStringBuilder append(String text)
```

Adds the characters of `text` to the end of the builder, in their original order.

- Returns the same builder instance.
- If `text` is empty, the contents remain unchanged.
- If `text` is `null`, throws `NullPointerException` and leaves the contents unchanged.

## `reverse`

```java
public MyStringBuilder reverse()
```

Reverses the order of the stored `char` values.

- Returns the same builder instance.
- If the builder is empty or contains one character, its contents remain unchanged.
- No special handling is required for surrogate pairs. Reversing their individual `char` values may change how some symbols, such as emoji, are displayed.

## `apply`

```java
public MyStringBuilder apply(UnaryOperator<Character> operation)
```

Applies `operation` to the stored characters and replaces each character with the result.

- Processes characters from first to last and invokes the operation once for each character reached.
- Returns the same builder instance when all characters are processed successfully.
- If the builder is empty and the operation is valid, the operation is not invoked.
- If `operation` is `null`, throws `NullPointerException`, even when the builder is empty.
- If the operation returns `null` for a character, stops processing and throws `NullPointerException`.
- If the operation throws an exception, stops processing and propagates that exception.
- If the operation returns `null` or throws an exception, the builder's contents remain as they were before the call, and the remaining characters are not processed.

The unchanged-content guarantee assumes that the supplied operation does not itself modify the same builder. It does not undo external side effects of the operation, such as printing.

## `toString`

```java
@Override
public String toString()
```

Returns a string made from the builder's current characters, in order.

- Does not change or clear the builder's contents.
- Returns an empty string (`""`) when the builder is empty.
- The builder can still be used after `toString` is called.

## Example

```java
MyStringBuilder sb = new MyStringBuilder();

String result = sb.append("abc")
                  .append("def")
                  .reverse()
                  .apply(c -> Character.toUpperCase(c))
                  .toString();
```

The value of `result` is `"FEDCBA"`. The builder contains the same sequence of characters after the call to `toString`.