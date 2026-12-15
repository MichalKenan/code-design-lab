# Assumptions (AI)

Scope: this analysis is based only on the original description of exercise 2 (Builder – `MyStringBuilder`). It lists missing, ambiguous or unclear requirements. It does not propose the final specification or an implementation.

## 1. Method signatures and types

1. **`apply` parameter type.** The description says only "a suitable function" applied to every character. Is it `UnaryOperator<Character>`, `Function<Character, Character>`, or something else? This decides which lambdas compile, and the hidden tests use "different functions".
2. **Return types.** "Support fluent programming" is stated, but not what is returned. Is it the same instance (`this`), or a new `MyStringBuilder` each time? Are the methods public?
3. **`append` overloads.** The description mentions only a `String` argument. Are other overloads (`char`, `Object`, `int`, ...) expected, or only `String`?

## 2. Mutability and object identity (the biggest gap)

4. **In place or copy?** Do `append`, `reverse` and `apply` modify the builder they are called on, or leave it unchanged and return a new builder? The description says "add to the end of the list" and "reverse the order", which suggests mutation, but never says so. It matters when a reference is kept: `b = sb.append("x")` and then `sb.toString()` give different results in the two models.
5. **Is `toString()` read-only?** Can it be called several times, in the middle of a chain, and can the builder be used afterwards? (Presumably yes, but it is not stated.)

## 3. Edge cases of input values

6. **`append(null)`.** Throw an exception (which one?), ignore it, or append the text `"null"` like `java.lang.StringBuilder`? Not defined.
7. **`append("")`.** Presumably a no-op, but not stated.
8. **`apply(null)`.** Exception, or ignored?
9. **Function returns `null`.** Since the elements are `Character` objects, the function can return `null`. Is that an error, is the element removed, or is it undefined behavior?
10. **Function throws an exception.** Does it propagate? Is the builder left unchanged, or partly transformed? No atomicity guarantee is specified.
11. **Empty builder.** `reverse()`, `apply(f)` and `toString()` on an empty builder: presumably no-op and `""`. Not stated.
12. **Characters outside the BMP / surrogate pairs.** The buffer holds UTF-16 `char`s. Should `reverse` keep a surrogate pair together (as `StringBuilder.reverse` does) or reverse code units naively? Should `apply` see code units or code points? The `Character` list and the `char` lambda suggest code units, but this is not stated.

## 4. Semantics of `apply`

13. **One-to-one mapping.** Because the function maps `Character` to `Character`, the length never changes. Is that the intended contract, and is each character processed exactly once, in order, from first to last? Order matters for stateful lambdas (for example a counter).
14. **Which characters?** "Every character" is clear. But the example turns lower case into upper case by subtracting a fixed offset from all characters, including non-letters. Is it correct that the builder does not filter or validate, and that the function's output is stored as is?

## 5. Constraints on the implementation

15. **What does "do not use StringBuilder/StringBuffer" cover?** May the code use `String` helpers (`String.valueOf(char[])`, `String.join`, `String.chars()`), streams, `Collections.reverse`, `Collections.swap`, or `Collectors.joining` (which uses `StringBuilder` internally)? Is the restriction only on explicit use in the source, or also on indirect use?
16. **What may be changed in the provided file?** The skeleton has a "do not change" section (field and constructors) and `// implement ...` placeholders. Can helper methods, extra fields, extra constructors or extra imports be added? The existing imports (`List`, `UnaryOperator`) hint at the intended types, but the description does not say so.
17. **Access to `buff`.** The field is package-private and visible to other classes in `package test`. Can tests (or other code) read or modify it directly? Are there invariants that must hold on it (no `null` elements, order = string order)?
18. **Constructor with `char...`.** Behavior for a `null` array (`new MyStringBuilder((char[]) null)`) is not covered, and the constructors cannot be changed.

## 6. Non-functional requirements

19. **Performance and size limits.** No complexity requirement is stated. Is O(n) per operation expected? Could the hidden tests use very large strings or very long chains?
20. **Thread safety.** Not mentioned. Presumably not required, but not stated.
21. **Other `StringBuilder` features.** The description says "imitate StringBuilder", but only four methods are listed. Are `length()`, `charAt`, `insert`, `equals`, `hashCode` or others out of scope? (Presumably yes.)

## 7. Testing and submission

22. **Hidden test.** "The submission-mode test is more complex" but no details are given. It is unclear which behaviors beyond the example are checked (null handling, empty values, exceptions, identity of the returned object).
23. **Submission scope.** The description names the file `MyStringBuilder.java` and the package `test`, but does not say explicitly whether `MainTrain.java` is part of the submission (the general note only says to submit sources under package `test`).
24. **Wording of the example.** The comment says the function changes "lower case to upper case", while the lambda subtracts a fixed offset from every character. This is only an illustration, but it shows that the builder is expected to be agnostic about what the function does.
