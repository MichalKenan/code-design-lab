# Reflection

## What I expected
I expected the guardrails to improve the reliability of the
solution without adding unnecessary complexity.

## What actually happened
Both AI solutions passed the lecturer's test. However, additional
tests showed that the unconstrained solution missed 5 notifications
in 300 concurrent registration tests and did not handle cancellation
properly. The guarded solution had no missed notifications in
the same number of tests and handled cancellation correctly.

## Most important difference
The guarded solution introduced a done flag and synchronized
blocks to coordinate observer registration with computation
completion. This prevented the race condition observed in the
first solution.

## What I learned

I learned that passing the provided tests does not necessarily
mean that a concurrent solution is correct. I also learned the
difference between visibility, provided by volatile, and atomicity,
provided here by synchronized.

## What I changed
I refined the initial guardrails after reviewing the AI's feedback.
I adopted the guarded implementation as my final solution and
improved its documentation and readability without changing its
behavior.

I accepted the repeated late observer registration limitation
to avoid unnecessary complexity.

## What I would do next time
I would define concurrency constraints and edge cases before
implementation and test different thread execution orders instead
of relying only on the provided tests.

## Exercise-specific insight
The most significant guardrail was race-free observer registration.
It required an additional completion flag, synchronization, and
an override of addObserver().

Without this guardrail, a solution could pass the lecturer's test
but still miss observer notifications because of thread scheduling.