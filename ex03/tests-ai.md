# Tests (AI)

Additional test cases for `Q3.calc(String)` and the `Expression` classes. These only add to `tests-human.md`; cases already there (basic operators, `3+4*5`, `(3+4)*5`, `2*(3+(4*5))`, `8-3-2`, `8/4/2`, `10-(2+3)`, `12+34`, `3.5+5.5`, `7/2`, `1/4`, `42`, `3+`, `(3+5`, `3+x`) are not repeated.

## How to read this file

- **Defined**: the behavior follows from the exercise (the class diagram, the Shunting Yard diagram, and the `double` return type).
- **Assumption**: the exercise does not say. I picked the most natural answer, and it must be decided before the test goes into `tests-final.md`.
- **Open question**: the exercise gives no basis for an answer. No expected result is claimed.
- For invalid input the exercise names no exception type, and `calc` declares no checked exception. These tests only require that *some* exception is thrown, not a specific class.
- For results that may carry floating-point error, "≈" means "equal within a small tolerance, such as 1e-9".

## A. Operator order and associativity (Defined)

The Shunting Yard diagram pops an operator from the stack only if the stack top has *greater* precedence. The diagram does not spell out the case of *equal* precedence. Left-to-right evaluation is the standard reading and matches `8-3-2` in the human tests, so I treat it as defined.

| ID | Input | Expected | What it checks |
|---|---|---:|---|
| A1 | `2-3+4` | `3` | `-` then `+` at equal precedence, left to right. A right-associative bug gives `-5`. |
| A2 | `8/2*4` | `16` | `/` then `*` at equal precedence. A right-associative bug gives `1`. |
| A3 | `2*3/4` | `1.5` | `*` then `/`, left to right. |
| A4 | `10-2-3-1` | `4` | A longer chain of the same operator. |
| A5 | `100/10/5*2` | `4` | A mixed `/` and `*` chain with three operators at one level. |
| A6 | `2*3+4*5` | `26` | Two higher-precedence groups on either side of a lower one. |
| A7 | `2+3*4-5` | `9` | Low, high, low: the stack must pop in the correct order. |
| A8 | `1-2-3` | `-4` | A negative intermediate and final result without a unary minus in the input. |
| A9 | `2-10*3` | `-28` | A negative result from a precedence case. |
| A10 | `3-5` | `-2` | A negative result of a simple subtraction. |
| A11 | `0-3` | `-3` | The `0-x` form that the supplied example uses in place of a unary minus. |

## B. Parentheses (Defined)

| ID | Input | Expected | What it checks |
|---|---|---:|---|
| B1 | `(3)` | `3` | A single number in parentheses. |
| B2 | `((3))` | `3` | Redundant nested parentheses around a single number. |
| B3 | `(1+2)*(3+4)` | `21` | Two parenthesized groups as operands of one operator. |
| B4 | `2*(3+4)*5` | `70` | A group in the middle of a chain. |
| B5 | `((2+3)*(4-1))` | `15` | A fully parenthesized expression with a group on each side. |
| B6 | `(((1+2)+3)+4)` | `10` | Left-nested parentheses three levels deep. |
| B7 | `100-(50-(20-5))` | `65` | Right-nested subtraction. The operand order at every level matters. |
| B8 | `(8-3)-2` | `3` | The group is on the left and the result equals the unparenthesized case. |
| B9 | `8-(3-2)` | `7` | Same numbers as B8 with the group on the right. This differs from B8. |
| B10 | `(8/4)/2` | `1` | A division group on the left. |
| B11 | `8/(4/2)` | `4` | A division group on the right. This differs from B10. |
| B12 | `2*(3)` | `6` | A parenthesized single number as an operand. |
| B13 | `(2+3)*4-(1+1)` | `18` | A group before and after a lower-precedence operator. |

## C. Numbers (Defined unless marked)

| ID | Input | Expected | What it checks |
|---|---|---:|---|
| C1 | `0` | `0` | Zero as a single number. |
| C2 | `0.5` | `0.5` | A decimal below one, with a leading zero. |
| C3 | `3.50` | `3.5` | A trailing zero in the fraction. |
| C4 | `0.5*0.5` | `0.25` | Decimal operands with an exact binary result. |
| C5 | `1.5+1.5` | `3` | Decimals whose sum is an integer. |
| C6 | `10/4` | `2.5` | Integer operands with a non-integer result. This is not integer division. |
| C7 | `123456789+987654321` | `1111111110` | Multi-digit operands read in full. The sum is within the `int` range, so this is a multi-digit number test only. C8 covers a result outside the `int` range. |
| C8 | `1000000*1000000` | `1000000000000` | An intermediate value that overflows `int`. The exact result in `double` is `1e12`. |
| C9 | `0.1+0.2` | ≈ `0.3` | Floating-point error (`0.30000000000000004`). The test must use a tolerance. See section G. |
| C10 | `007+1` | `8` (Assumption) | Leading zeros in an integer. It is not stated whether `007` is a number or an error. |
| C11 | `.5` | Open question | A number with no leading digit. It is not stated whether it is valid. |
| C12 | `5.` | Open question | A number with a trailing decimal point. |
| C13 | `1e3` | Open question | Scientific notation. The exercise defines no such syntax. The safest assumption is "invalid". |

## D. Invalid input (Assumption: a specific exception type is not required)

The human tests cover `3+`, `(3+5` and `3+x`. These cases are ones that a Shunting Yard implementation that does not validate its input might accept silently, and return a wrong number instead of failing.

| ID | Input | Expected | What it checks |
|---|---|---|---|
| D1 | `3+4)` | Throws | An extra closing parenthesis. The diagram pops until a `(` is found, and there is none. |
| D2 | `(3+4))` | Throws | An extra closing parenthesis after a balanced group. |
| D3 | `((3+4)` | Throws | An unclosed parenthesis in a nested expression. |
| D4 | `)3+4(` | Throws | Parentheses in the wrong order, though the counts are balanced. |
| D5 | `()` | Throws | An empty pair of parentheses. |
| D6 | `3+*4` | Throws | Two operators in a row. |
| D7 | `*3` | Throws | A leading binary operator. |
| D8 | `3*` | Throws | A trailing binary operator. Similar to `3+` in the human tests, but with a different operator. |
| D9 | `+` | Throws | An operator with no operands. |
| D10 | `3+4 5` | Decision needed (depends on the whitespace rule in section F) | Two numbers separated by a space. If all whitespace is removed before tokenization, this becomes `3+45` = `48`. If whitespace is allowed only between tokens, or is not allowed at all, it is invalid and should throw. The extra operand must never be silently ignored. |
| D11 | `(3+4)(5)` | Throws | Adjacent groups. Implicit multiplication is not part of the exercise. |
| D12 | `3(4)` | Throws | A number directly followed by a group. Same reason as D11. |
| D13 | `(3+4)5` | Throws | A group directly followed by a number. |
| D14 | `1.2.3` | Throws | A number with two decimal points. |
| D15 | `abc` | Throws | No valid token. Similar to `3+x`, but nothing valid is present. |
| D16 | `3+(4*)` | Throws | A missing operand inside a group. |
| D17 | `(+3)` | Open question | A unary plus. See section E. |

### D-open: empty and null input

| ID | Input | Expected | What it checks |
|---|---|---|---|
| D18 | `""` (empty string) | Open question. Throws is the natural choice. | An expression with no tokens. A naive loop might return `0` or fail on an empty stack. |
| D19 | `"   "` (only spaces) | Open question. It depends on the whitespace decision in section F. | A blank expression. |
| D20 | `null` | Open question. A `NullPointerException` or `IllegalArgumentException` are both reasonable. | A null argument. The method's `String` parameter does not forbid it. |

## E. Unary operators (Open question)

The exercise defines only the binary classes `Plus`, `Minus`, `Mul` and `Div`, and no unary class. The class diagram therefore gives no direct way to build `-3`. The supplied example writes `0-3.0` instead of `-3.0`, which suggests the exercise does not expect unary minus, but this is not stated. `tests-human.md` already lists `-3+5` as an open case. These are the related cases to settle together.

| ID | Input | Possible expected | What it checks |
|---|---|---|---|
| E1 | `-3+5` | `2`, or throws | A minus at the start of the expression (already in `tests-human.md`). |
| E2 | `3*-2` | `-6`, or throws | A minus after another operator. |
| E3 | `3--2` | `5`, or throws | Two minus signs in a row. This is the case that most clearly separates "unary minus supported" from "two binary operators". |
| E4 | `-(3+4)` | `-7`, or throws | A minus before a group. |
| E5 | `(-3)+5` | `2`, or throws | A minus right after an opening parenthesis. |
| E6 | `+3` | `3`, or throws | A unary plus. |

If unary minus is rejected, E1–E6 all become "Throws" tests and double as input-validation tests. If it is supported, the decision about where it sits in the precedence order is also needed. For example, whether `-2*3` is `(-2)*3` or `-(2*3)` does not change the result, but `-2-3` and `2--3` depend on the parsing rules.

## F. Whitespace (Open question)

`tests-human.md` already lists `3 + 4 * 5`. The exercise says nothing about whitespace, and the examples contain none.

| ID | Input | Possible expected | What it checks |
|---|---|---|---|
| F1 | `3 + 4 * 5` | `23`, or throws | Spaces around operators (already in `tests-human.md`). |
| F2 | ` 3+4 ` | `7`, or throws | Leading and trailing spaces. |
| F3 | `( 3 + 4 ) * 5` | `35`, or throws | Spaces inside parentheses. |
| F4 | `1 2+3` | Decision needed: `15` if all whitespace is removed before tokenization; throws if whitespace is allowed only between tokens, or not allowed | Whitespace between two digits. Removing all whitespace first merges the digits into `12`. This is the case that shows what "whitespace is allowed" means in practice. |
| F5 | `3\t+\n4` | `7`, or throws | Tabs and newlines. Only matters if whitespace is allowed. |

D10 (`3+4 5`) and F4 (`1 2+3`) both depend on the same decision: how whitespace between two numbers is handled. The two possible rules give different results (merge the digits, or reject the input). Decide the rule first, then set the expected result of D10 and F4 to match.

## G. Division by zero and special `double` values (Open question)

The method returns `double`, and Java's `double` division does not throw. The exercise says nothing about division by zero.

| ID | Input | Possible expected | What it checks |
|---|---|---|---|
| G1 | `1/0` | `Infinity` (the natural `double` result), or throws | Division by zero. |
| G2 | `0-1/0` | `-Infinity`, or throws | The sign of an infinite result, written without a unary minus. |
| G3 | `0/0` | `NaN`, or throws | An undefined result. A test of this case must use `Double.isNaN`, not `==`. |
| G4 | `1/(2-2)` | Same as G1 | Division by zero from a computed zero divisor, not a literal. |
| G5 | `0/5` | `0` (Defined) | Zero as a dividend. This is valid and must not be treated like division by zero. |

If the final solution adjusts results that are very close to an integer (see the floating-point note in `tests-human.md`), G1–G3 also need a check that `Infinity` and `NaN` pass through that rule unchanged.

## H. Floating-point results (Assumption: depends on the rule chosen for the final solution)

`tests-human.md` already notes `7.5*(4.3+(6-12.3))/(0-3.0)` and the idea of adjusting results that are extremely close to an integer. These cases check that such a rule is neither missing nor too aggressive. The expected values here come from exact arithmetic. A "tolerance" below means a comparison like `Math.abs(actual - expected) < 1e-9`.

| ID | Input | Expected | What it checks |
|---|---|---:|---|
| H1 | `0.1+0.2` | `0.3` with tolerance | The same as C9. The result is near `0.3`, which is not an integer, so a "snap to integer" rule must leave it alone. |
| H2 | `1/3` | `0.333333…` with tolerance | A repeating decimal. A rule that rounds to a fixed number of decimal places must not turn this into `0.33`. |
| H3 | `1/1000000` | `0.000001` with tolerance | A small but legitimate non-zero result. A rule that treats "very small" as zero would break this. |
| H4 | `0.1*3` | `0.3` with tolerance | A product whose result is not an integer, and which has floating-point error. |
| H5 | `3.0000001+0` | `3.0000001` with tolerance | A legitimate value very near an integer, but outside any reasonable snapping tolerance. This test is only meaningful once the snapping threshold is chosen (for example 1e-9). It checks that the threshold is not too wide. |
| H6 | `0.1+0.7` | `0.8` with tolerance | Another common binary-representation error case (`0.7999999999999999`). |
| H7 | `100*1.1` | `110` with tolerance | A result that is near an integer because of error (`110.00000000000001`). If a snapping rule exists, this should return exactly `110`. If none exists, the test should use a tolerance. |

H5 and H7 pull in opposite directions on purpose. Together they pin down the snapping rule: H7 says "snap tiny error", and H5 says "do not snap real data".

## I. Robustness and state

| ID | Input | Expected | What it checks |
|---|---|---|---|
| I1 | `calc("3+")` throws, then `calc("1+1")` | `2` for the second call | No state is left over after a failed call. This matters if the stacks or queue are fields and not local variables. |
| I2 | `calc("2+3")` called twice in a row | `5` both times | Repeated calls give the same result. |
| I3 | `calc("(1+2")` throws, then `calc("3*4")` | `12` for the second call | A failure with a non-empty operator stack, followed by a fresh call. |
| I4 | `1+1+1+…+1` with 1000 ones | `1000` | A long expression. The stack and queue must not have a small fixed capacity. |
| I5 | `(` × 1000, then `1`, then `)` × 1000 | `1` | Deep nesting. A recursive-descent parser might overflow the call stack. An iterative Shunting Yard should handle it. The depth is a robustness limit, not a requirement in the exercise, so treat any failure here as informative and not as a definite bug. |

## J. Expression classes (Defined by the class diagram)

The exercise requires the classes `Expression`, `Number`, `BinaryExpression`, `Plus`, `Minus`, `Div` and `Mul` as well as `calc`. These tests build objects directly and do not use the parser, so they test the Interpreter classes on their own.

| ID | Construction | Expected `calculate()` | What it checks |
|---|---|---:|---|
| J1 | `new Number(3)` | `3` | A leaf returns its value. |
| J2 | `new Plus(new Number(3), new Mul(new Div(new Number(4), new Number(2)), new Number(5)))` | `13` | The example from the exercise text, built by hand. |
| J3 | `new Minus(new Number(8), new Number(3))` | `5` | `left - right`. A swapped-operands bug gives `-5`. |
| J4 | `new Div(new Number(8), new Number(2))` | `4` | `left / right`. A swapped-operands bug gives `0.25`. |
| J5 | `new Minus(new Number(10), new Plus(new Number(2), new Number(3)))` | `5` | A composite expression as the right operand. |
| J6 | The same expression object calculated twice | The same value both times | `calculate()` has no side effects. |
| J7 | `new Div(new Number(1), new Number(0))` | `Infinity` (or the decision made in section G) | Division by zero at the class level must agree with `calc`. |

## Summary of decisions needed before `tests-final.md`

1. Unary minus and plus: supported or rejected (E1–E6).
2. Whitespace: ignored, rejected, or allowed only between tokens (F1–F5, D19).
3. Division by zero: `Infinity`/`NaN`, or an exception (G1–G4, J7).
4. Numbers such as `.5`, `5.`, `007` and `1e3` (C10–C13).
5. Empty and `null` input (D18–D20).
6. The floating-point rule and its threshold (H1–H7, C9).
