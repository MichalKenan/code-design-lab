# Exercise 7 – MyFuture: Behavior Gap Analysis (AI)

Scope: expected behavior only. No code, no implementation details.
Source: only the original Exercise 7 text and the course submission instructions.
`MyFuture` is a small imitation of `CompletableFuture`. It does **not** need to copy every feature of `CompletableFuture`.

Legend: **[E]** = explicit in the assignment. **[S]** = my suggestion or interpretation.

---

## 1. Behaviors explicitly defined in the original requirements

| # | Behavior | Source |
|---|----------|--------|
| E1 | `MyFuture<T>` has three operations: `set`, `thenDo`, `finallyDo`. | [E] |
| E2 | `thenDo` takes a function. The function may return a **different type** than its input (e.g. `String -> Integer`). | [E] |
| E3 | `thenDo` calls can be **chained** (`mf.thenDo(...).thenDo(...)`), so `thenDo` returns something that supports further `thenDo` / `finallyDo`. | [E] (implied by example) |
| E4 | `finallyDo` takes a consumer. It receives the value "when it arrives" and returns nothing. | [E] |
| E5 | `finallyDo` **ends the chain**. | [E] |
| E6 | All `thenDo` / `finallyDo` registrations can be made **before** any value exists. | [E] |
| E7 | `set(value)` provides the value and starts a **chain reaction**. All registered actions run **in the order they were defined**. | [E] |
| E8 | In the example, `set("42")` prints `result1: 84` and `sum[0]` becomes 84. | [E] |

---

## 2. Missing, unclear, or ambiguous behaviors

Each item gives the question, possible behaviors, and a suggested default. All defaults are marked **[S]**.

### 2.1 What does `thenDo` return?
The text only says calls can be chained.
- **A. A new `MyFuture` for the mapped value.** Natural for `T -> R` type changes, and each step has its own type.
- **B. The same object.** Not possible to type correctly when the type changes, so it is unlikely.

**[S] Suggestion:** A. Each `thenDo` creates the next stage in a pipeline.

### 2.2 Is it a single line or can it branch?
What if the user calls `thenDo` twice on the **same** object?
```
mf.thenDo(A);
mf.thenDo(B);
```
- **A. Branching:** both A and B receive the original value (like `CompletableFuture`).
- **B. Replace:** the second call overrides the first.
- **C. Error:** only one continuation allowed per object.

Trade-off: branching is the most flexible and matches what users expect, but needs a rule for the order (see 2.6). Option C is simplest but must be reported clearly.

**[S] Suggestion:** A (branching), with registration order as execution order.

### 2.3 What happens when `set` is called more than once?
The text assumes one value. It says nothing about a second call.
- **A. Ignore** the second call silently (first value wins).
- **B. Reject** it with an error.
- **C. Re-run** the whole chain with the new value.
- **D.** Return `true/false` to say whether the call took effect.

Trade-off: A is safe but hides bugs. B is explicit. C breaks the "future" idea (a future completes once).

**[S] Suggestion:** a future completes **once**. The second `set` has no effect on the chain. Choose between "silent ignore" and "report an error" and document it.

### 2.4 What happens when `thenDo` / `finallyDo` is called **after** `set`?
The text covers only registration *before* `set`. Late registration is a very common real use.
- **A. Run immediately** with the already-known value (as if registered earlier).
- **B. Never run** (registered too late).
- **C. Error.**

**[S] Suggestion:** A. A future with a known value should serve late listeners. Question to settle: does the late action run **before `thenDo` returns** or at some later time?

### 2.5 What if `thenDo` is called after `finallyDo`?
`finallyDo` "stops the chain". It returns nothing, so with a typed API the user normally cannot chain after it. But the user can still keep a reference to the earlier object and call `thenDo` on it.
- This is only a problem in the case of branching (see 2.2).
- If branching is allowed, then adding more actions to an earlier stage is fine and `finallyDo` just ends **its own** branch.

**[S] Suggestion:** `finallyDo` ends the branch it was called on. It does not lock the earlier stages.

### 2.6 Order of execution
"In the order defined" is clear for a straight line. It is unclear when there are several registrations on one stage (branching) or when actions are added late.
- Within one stage: order of registration.
- Across stages in a line: first stage, then second, etc. (clear).
- Between branches: all actions of branch 1 first, or interleaved by depth? 

**[S] Suggestion:** depth-first, by registration order. For each stage, run its registered continuations one by one in the order registered, and each one fully completes its own downstream actions before the next sibling begins.

### 2.7 When exactly does the chain run relative to `set`?
"Chain reaction on `set`" does not say whether `set` returns **after** the chain finishes or **before**.
- **A. Synchronous:** when `set` returns, all actions have already finished (the example's `sum[0]` is already 84 on the next line).
- **B. Asynchronous:** `set` returns at once and actions run later.

The example reads naturally as synchronous (nothing waits before checking the result). However the exercise is about "Future", where asynchrony is common.

**[S] Suggestion:** A (synchronous), because it is predictable and simple to test. This is a **decision to make explicitly**.

### 2.8 Exceptions inside a function / consumer
Not mentioned at all.
- **A. Propagate** the exception to the caller of `set`. Remaining actions stop.
- **B. Stop only the broken branch**, other branches continue.
- **C. Swallow** it (bad: hides bugs).
- **D.** Add an error handler (out of scope; this is `CompletableFuture` territory).

**[S] Suggestion:** do not add an error-handling API. Pick one simple rule (e.g. A or B) and state it. After a failure, downstream actions of the failed step do **not** run.

### 2.9 `null` handling
- `set(null)`: allowed? If allowed, do the actions run with `null`?
- A `thenDo` function that returns `null`: does the next step run with `null`, or does the chain stop?
- `thenDo(null)` or `finallyDo(null)` (null function/consumer): error or ignore?

**[S] Suggestion:** treat `null` as a normal value (actions run with `null` and the user's own code must handle it). A null *function or consumer* is a usage error and is rejected early.

### 2.10 Can the value be read?
The assignment gives no `get`. A user who wants the result can only use `finallyDo`.

**[S] Suggestion:** do not add `get`. Stay with the three operations given.

### 2.11 What does `set` return? What does `finallyDo` return?
`set` is used as a statement in the example, `finallyDo` is last in the example.
- Both returning nothing is consistent with the example.

**[S] Suggestion:** `set` returns nothing (or at most a simple success flag if 2.3 needs one). `finallyDo` returns nothing.

### 2.12 No `finallyDo` at all
A chain of `thenDo` calls with no `finallyDo`.
- Is it valid? Do the `thenDo` functions still run on `set`?

**[S] Suggestion:** yes. `thenDo` functions run on `set` even if nobody ends the chain. `finallyDo` is only a way to consume the final value.

### 2.13 Several `finallyDo` calls on the same stage
Same question as 2.2 for the ending action. Natural answer under branching: all of them run, in registration order.

### 2.14 Actions that call back into the future
What if a function passed to `thenDo` itself calls `set` or registers a new `thenDo` on the same object while the chain is running?
- Rare. It is acceptable to call this "unsupported / unspecified" instead of designing it.

**[S] Suggestion:** mark as out of scope, but state that explicitly in the spec.

### 2.15 Using one future from several threads
The assignment is called "CompleteableFuture" and is in a course with a parallel-programming part, but it says nothing about multiple callers.
- Is `set` allowed from a different thread than `thenDo`?
- If `set` and `thenDo` race, must the action run **exactly once**?

**[S] Suggestion:** require the weak but important guarantee: **every registered action runs exactly once**, with the right value, regardless of whether `thenDo` happens just before or just after `set`. Do not require more (no promise about which thread runs the action) unless you decide it matters.

---

## 3. Event orderings to consider

| # | Ordering | Defined by original? | Suggested behavior [S] |
|---|----------|---------------------|------------------------|
| O1 | `thenDo`…`thenDo`…`finallyDo`, then `set` | Yes (the example) | Run in order, once each. |
| O2 | `set`, then `thenDo` / `finallyDo` | No | Late action runs with the stored value (see 2.4). |
| O3 | `thenDo`, `set`, `thenDo`, `finallyDo` (mixed) | No | Early action runs at `set`; late actions run at registration time. Order for one stage is still registration order. |
| O4 | `set` called twice | No | Second call has no effect on the chain (see 2.3). |
| O5 | `set` with no actions registered | No | Valid. Nothing happens, value is kept for late actions. |
| O6 | Actions registered, `set` never called | No | Nothing runs. This is normal, not an error. |
| O7 | Two `thenDo` on same object, then `set` | No | Both run, in registration order (see 2.2). |
| O8 | `finallyDo` registered before an earlier-stage `thenDo` | No | Independent branches (see 2.5). |
| O9 | Function throws in the middle, then more steps | No | Downstream steps do not run (see 2.8). |

---

## 4. Relevant edge cases

1. `set` with an empty string or a value the first function cannot parse (e.g. `"abc"` into `parseInt`). This tests exception behavior.
2. A function returning `null` in the middle of a chain.
3. A long chain (many `thenDo` stages) – the order must still be preserved.
4. A chain whose types change several times (`String -> Integer -> Double -> String`).
5. A `thenDo` function with a side effect only (the function still returns a value that is used by the next step).
6. `finallyDo` as the **only** registration.
7. Reusing the same lambda/consumer object in two registrations (should run twice).
8. Late registration on a stage in the middle of a chain, after `set` (the stage already has its value).

---

## 5. Decisions to make before implementation

Priority is from most to least important for correctness of the exercise.

| Priority | Decision | Options (see section) |
|----------|----------|-----------------------|
| High | Does `set` return after the whole chain ran (synchronous), or earlier? | 2.7 |
| High | What happens on `set` called a second time? | 2.3 |
| High | What happens when an action is registered after `set`? | 2.4 |
| High | Branching or single continuation per object? | 2.2 |
| Medium | Exceptions in user functions | 2.8 |
| Medium | `null` values and `null` functions | 2.9 |
| Medium | Exactly-once guarantee when `set` and registration race | 2.15 |
| Low | Execution order between branches | 2.6 |
| Low | Several `finallyDo` on one stage | 2.13 |
| Low | Re-entrant calls from inside an action | 2.14 |

---

## 6. Behaviors that are probably out of scope

The assignment does not ask for these. Adding them would only add complexity: [S]
- `get` / `join` / blocking until the value arrives.
- Combining futures (`thenCombine`, `allOf`, `anyOf`).
- Error handlers (`exceptionally`, `handle`).
- Cancellation, timeouts.
- Async variants (`thenApplyAsync` and similar).
- `thenCompose` (functions that return a future).

---

## 7. Warning: avoid filling gaps from `CompletableFuture`

Some behaviors above (late registration runs immediately, completes once, exceptions skip downstream steps) match what Java's `CompletableFuture` does. That is a reasonable guide, but the spec should state each rule **explicitly**, because `MyFuture` has a smaller API (`set`, `thenDo`, `finallyDo`) and different names. A reader (or an AI) should not need to guess what `CompletableFuture` would do.

---

## 8. Summary of main gaps

1. What `thenDo` returns, and whether several continuations on one object are allowed.
2. What happens on a second `set`.
3. What happens when `thenDo` / `finallyDo` is called after `set`.
4. Whether `set` completes the whole chain before returning.
5. Exceptions and `null`.
6. The exactly-once guarantee when registration and `set` happen close together.
