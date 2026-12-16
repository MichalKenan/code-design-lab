package test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Parses and calculates arithmetic expressions.
 */
public class Q3 {

    private static final double EPSILON = 0.000000000001;

    /**
     * Calculates the result of an arithmetic expression.
     *
     * @param expression the expression to calculate
     * @return the calculated result
     * @throws IllegalArgumentException if the expression is invalid
     */
    public static double calc(String expression) {
        if (expression == null) {
            throw new IllegalArgumentException("Expression is null");
        }

        List<String> postfix = toPostfix(expression);
        double result = build(postfix).calculate();

        // Adjust finite results that are extremely close to an integer.
        if (!Double.isNaN(result) && !Double.isInfinite(result)) {
            double nearest = Math.rint(result);

            if (Math.abs(result - nearest) < EPSILON) {
                return nearest;
            }
        }

        return result;
    }

    /**
     * Converts an infix expression to postfix using Shunting Yard.
     */
    private static List<String> toPostfix(String expression) {
        List<String> output = new ArrayList<>();
        Deque<String> operators = new ArrayDeque<>();
        boolean expectOperand = true;
        int i = 0;

        while (i < expression.length()) {
            char current = expression.charAt(i);

            if (current == ' ' || current == '\t'
                    || current == '\n' || current == '\r') {
                i++;

            } else if (isDigit(current)) {
                if (!expectOperand) {
                    throw new IllegalArgumentException("Unexpected number at " + i);
                }

                int start = i;

                while (i < expression.length() && isDigit(expression.charAt(i))) {
                    i++;
                }

                if (i < expression.length() && expression.charAt(i) == '.') {
                    i++;
                    int fractionStart = i;

                    while (i < expression.length() && isDigit(expression.charAt(i))) {
                        i++;
                    }

                    if (i == fractionStart) {
                        throw new IllegalArgumentException("Digit expected after '.'");
                    }
                }

                output.add(expression.substring(start, i));
                expectOperand = false;

            } else if (current == '(') {
                if (!expectOperand) {
                    throw new IllegalArgumentException("Unexpected '(' at " + i);
                }

                operators.push("(");
                i++;

            } else if (current == ')') {
                if (expectOperand) {
                    throw new IllegalArgumentException("Unexpected ')' at " + i);
                }

                while (!operators.isEmpty() && !operators.peek().equals("(")) {
                    output.add(operators.pop());
                }

                if (operators.isEmpty()) {
                    throw new IllegalArgumentException("Unbalanced ')'");
                }

                operators.pop(); // Remove the matching '('.
                i++;

            } else if (isOperator(String.valueOf(current))) {
                if (expectOperand) {
                    throw new IllegalArgumentException("Unexpected operator at " + i);
                }

                String operator = String.valueOf(current);

                // Equal-precedence operators are processed from left to right.
                while (!operators.isEmpty()
                        && isOperator(operators.peek())
                        && precedence(operators.peek()) >= precedence(operator)) {
                    output.add(operators.pop());
                }

                operators.push(operator);
                expectOperand = true;
                i++;

            } else {
                throw new IllegalArgumentException(
                        "Unknown character '" + current + "' at " + i
                );
            }
        }

        if (expectOperand) {
            throw new IllegalArgumentException("Expression is empty or incomplete");
        }

        while (!operators.isEmpty()) {
            String top = operators.pop();

            if (top.equals("(")) {
                throw new IllegalArgumentException("Unbalanced '('");
            }

            output.add(top);
        }

        return output;
    }

    /**
     * Builds an expression tree from postfix tokens.
     */
    private static Expression build(List<String> postfix) {
        Deque<Expression> operands = new ArrayDeque<>();

        for (String token : postfix) {
            if (isOperator(token)) {
                // The last operand read is the right side.
                Expression right = operands.pop();
                Expression left = operands.pop();

                switch (token) {
                    case "+":
                        operands.push(new Plus(left, right));
                        break;
                    case "-":
                        operands.push(new Minus(left, right));
                        break;
                    case "*":
                        operands.push(new Mul(left, right));
                        break;
                    default:
                        operands.push(new Div(left, right));
                        break;
                }
            } else {
                operands.push(new Number(Double.parseDouble(token)));
            }
        }

        return operands.pop();
    }

    /**
     * Checks whether a character is a digit from 0 to 9.
     */
    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    /**
     * Checks whether a token is a supported operator.
     */
    private static boolean isOperator(String token) {
        return token.equals("+") || token.equals("-")
                || token.equals("*") || token.equals("/");
    }

    /**
     * Returns the precedence of a supported operator.
     */
    private static int precedence(String operator) {
        return operator.equals("*") || operator.equals("/") ? 2 : 1;
    }
}