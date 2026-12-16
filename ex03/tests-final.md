# Tests (Final)

These tests describe the behavior selected for `Q3.calc` and the expression classes.

## Valid expressions

| Input | Expected result | What it checks |
|---|---:|---|
| `3+5` | `8` | Addition |
| `8-3` | `5` | Subtraction and operand order |
| `4*5` | `20` | Multiplication |
| `8/2` | `4` | Division and operand order |
| `3+4*5` | `23` | Multiplication before addition |
| `20-8/2` | `16` | Division before subtraction |
| `(3+4)*5` | `35` | Parentheses change the order |
| `3*(2+4)` | `18` | Parentheses on the right |
| `2*(3+(4*5))` | `46` | Nested parentheses |
| `8-3-2` | `3` | Subtraction from left to right |
| `8/4/2` | `1` | Division from left to right |
| `2-3+4` | `3` | Subtraction and addition at equal precedence |
| `8/2*4` | `16` | Division and multiplication at equal precedence |
| `2*3/4` | `1.5` | Multiplication and division at equal precedence |
| `8-(3-2)` | `7` | Parenthesized right side of subtraction |
| `8/(4/2)` | `4` | Parenthesized right side of division |
| `10-(2+3)` | `5` | A nested expression as the right operand |
| `12+34` | `46` | Multi-digit numbers |
| `3.5+5.5` | `9` | Decimal numbers |
| `7/2` | `3.5` | Non-integer division result |
| `1/4` | `0.25` | More than one decimal place |
| `42` | `42` | A single number |
| `007+1` | `8` | Leading zeros |
| `3-5` | `-2` | A negative result without unary minus |
| `(0-3)+5` | `2` | A negative value written using binary subtraction |
| ` 3 + 4 * 5 ` | `23` | Spaces between tokens and around the expression |

## Invalid input

The following inputs must throw an exception. A specific exception type is not required.

| Input | What it checks |
|---|---|
| `3+` | Missing operand |
| `(3+5` | Missing closing parenthesis |
| `3+4)` | Extra closing parenthesis |
| `3+x` | Unknown character |
| `3+*4` | Invalid consecutive operators |
| `()` | Empty parentheses |
| `1.2.3` | Multiple decimal points in one number |
| `1 2+3` | Spaces do not combine separate numbers into `12` |
| `-3+5` | Unary minus is not supported |
| `3*-2` | Unary minus after an operator is not supported |
| `.5` | A decimal number must have a digit before the point |
| `5.` | A decimal number must have a digit after the point |
| `1e3` | Scientific notation is not supported |
| `""` | Empty input |
| `"   "` | Input containing only spaces |
| `null` | Missing input |

## Division by zero

| Input | Expected result |
|---|---|
| `5/0` | Positive infinity |
| `0/0` | `NaN` |
| `0/5` | `0` |

Use an appropriate way to check `NaN`; it is not equal to itself with `==`.

## Floating-point behavior

`Q3.calc` returns a `double`. For the final result only:

- If the result is finite and its distance from the nearest integer is less than `0.000000000001`, return that integer as a `double`.
- Otherwise, return the result without this adjustment.
- Do not change `Infinity` or `NaN`.

This is a chosen rule, not an explicit requirement in the original exercise. It may also change a legitimate result that is extremely close to an integer.

| Input | Expected result | What it checks |
|---|---:|---|
| `7.5*(4.3+(6-12.3))/(0-3.0)` | Exactly `5` | The supplied `MainTrain` comparison passes |
| `1/4` | `0.25` | Valid decimal results are preserved |
| `3.0000001+0` | Approximately `3.0000001` | A value outside the threshold is not changed to `3` |
| `1/1000000` | Approximately `0.000001` | A small non-zero result is not changed to zero |

Use a small tolerance when comparing the approximate results.

## Repeated calls

- Call `Q3.calc("2+3")` twice. Both calls should return `5`.
- Call `Q3.calc("3+")` and confirm that it throws an exception. Then call `Q3.calc("1+1")`, which should return `2`.

## Expression classes

These tests construct expression objects directly, without calling `Q3.calc`.

| Construction | Expected `calculate()` result | What it checks |
|---|---:|---|
| `new Number(3)` | `3` | A number returns its value |
| `new Minus(new Number(8), new Number(3))` | `5` | Subtraction keeps the operand order |
| `new Div(new Number(8), new Number(2))` | `4` | Division keeps the operand order |
| `new Plus(new Number(3), new Mul(new Div(new Number(4), new Number(2)), new Number(5)))` | `13` | The nested expression from the assignment |