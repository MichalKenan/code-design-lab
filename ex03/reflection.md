# Reflection

## What I expected

I expected the tests-first solution to handle more cases because the AI would see the tests before writing the code.

I also expected the tests to help me compare the two solutions.

## What actually happened

First, I asked the AI to solve the exercise directly. I saved the result in `ai-code-first/`.

The code-first solution passed four of the five `MainTrain` tests. The last test failed because the result was `5.000000000000003` instead of exactly `5`.

Then I prepared a list of tests and gave it to an AI in a new conversation. The tests-first solution passed `MainTrain` and the tests in `tests-final.md`.

I used the tests-first solution as the base for my final version. The final version also passed the tests.

## Most important difference

The main difference was how the two solutions handled results close to a whole number.

The code-first solution returned the result as it was. The tests-first solution changed a result that was very close to a whole number to that whole number.

This helped the tests-first solution pass the fifth `MainTrain` test.

## What I learned

I learned that tests can explain what I expect the code to do. They can describe both normal cases and cases that are not clear in the exercise.

I also learned that results using `double` are not always exact. For example, a calculation can return `5.000000000000003` instead of exactly `5`.

## What I changed

I used the tests-first solution as the base for the final version. I kept its input checks and its rule for results close to a whole number.

I also organized the code and added comments to make it easier to read.

## What I would do next time

Next time, I would think about different test cases early. I would test simple cases, complex cases, and invalid input.

I would also check which behaviors are written in the exercise and which ones I need to decide myself.

## Exercise-specific insight

One test asked for the fifth `MainTrain` expression to return exactly `5`. The code-first solution returned `5.000000000000003`, so the test failed.

The tests-first solution received a rule for results close to a whole number. It used this rule and returned a result equal to `5`.

This rule has a downside: it may also change a correct result that is very close to a whole number. The tests therefore check that other results, such as `0.25` and `0.000001`, stay unchanged.