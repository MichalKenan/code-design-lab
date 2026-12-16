# Tests (Human)

The following tests describe inputs and expected behavior for `Q3.calc`. They cover basic operations, operation order, parentheses, numbers, and invalid input.

| Test | Input | Expected result | What it checks |
|---|---|---:|---|
| Addition | `3+5` | `8` | Basic addition |
| Subtraction | `8-3` | `5` | Basic subtraction and operand order |
| Multiplication | `4*5` | `20` | Basic multiplication |
| Division | `8/2` | `4` | Basic division and operand order |
| Multiplication precedence | `3+4*5` | `23` | Multiplication before addition |
| Division precedence | `20-8/2` | `16` | Division before subtraction |
| Parentheses before multiplication | `(3+4)*5` | `35` | Parentheses change the operation order |
| Parentheses on the right | `3*(2+4)` | `18` | The expression inside parentheses is calculated first |
| Nested parentheses | `2*(3+(4*5))` | `46` | More than one level of parentheses |
| Repeated subtraction | `8-3-2` | `3` | Subtraction is evaluated from left to right |
| Repeated division | `8/4/2` | `1` | Division is evaluated from left to right |
| Complex right operand | `10-(2+3)` | `5` | A complete expression can be the right side of subtraction |
| Multiple digits | `12+34` | `46` | Multi-digit numbers are read correctly |
| Decimal numbers | `3.5+5.5` | `9` | Decimal numbers are read correctly |
| Decimal division result | `7/2` | `3.5` | Division can return a non-integer result |
| Decimal precision | `1/4` | `0.25` | The result keeps more than one digit after the decimal point |
| Single number | `42` | `42` | A single number can be evaluated as an expression |
| Missing operand | `3+` | Throws an exception | Invalid expressions are not accepted |
| Missing closing parenthesis | `(3+5` | Throws an exception | Unmatched parentheses are not accepted |
| Unknown character | `3+x` | Throws an exception | Unknown input is not accepted |

## Additional behavior to consider

The original exercise does not clearly define the following behavior. These cases should be reviewed before deciding whether to include them in the final test set.

| Test | Input | Possible expected result | What it checks |
|---|---|---:|---|
| Spaces | `3 + 4 * 5` | `23` | Whether spaces are allowed in an expression |
| Unary minus | `-3+5` | `2` | Whether a minus sign can appear before a number |

## Floating-point results

The method returns `double`. Some calculations may produce a result very close to the mathematical value without being exactly equal to it.

For example, the supplied `MainTrain` expects the following expression to return exactly `5`:

```text
7.5*(4.3+(6-12.3))/(0-3.0)
```

The code-first solution returned `5.000000000000003`.

For the final solution, consider adjusting a result that is extremely close to an integer. Define and test the rule carefully so that valid decimal results, such as `0.25`, are not changed incorrectly.