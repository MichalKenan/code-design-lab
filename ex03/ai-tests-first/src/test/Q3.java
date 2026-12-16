package test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class Q3 {

	// Results this close to an integer are returned as that integer (see tests-final.md).
	private static final double EPSILON = 0.000000000001;

	public static double calc(String expression) {
		if (expression == null)
			throw new IllegalArgumentException("expression is null");
		List<String> postfix = toPostfix(expression);
		double result = build(postfix).calculate();
		if (!Double.isNaN(result) && !Double.isInfinite(result)) {
			double nearest = Math.rint(result);
			if (Math.abs(result - nearest) < EPSILON)
				return nearest;
		}
		return result;
	}

	private static boolean isOperator(String t) {
		return t.equals("+") || t.equals("-") || t.equals("*") || t.equals("/");
	}

	private static int precedence(String op) {
		return (op.equals("*") || op.equals("/")) ? 2 : 1;
	}

	// Shunting-yard: infix string -> postfix queue. Validates syntax while reading.
	private static List<String> toPostfix(String s) {
		List<String> queue = new ArrayList<>();
		Deque<String> stack = new ArrayDeque<>();
		boolean expectOperand = true;
		int i = 0;
		while (i < s.length()) {
			char c = s.charAt(i);
			if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
				i++;
			} else if (c >= '0' && c <= '9') {
				if (!expectOperand)
					throw new IllegalArgumentException("unexpected number at " + i);
				int start = i;
				while (i < s.length() && Character.isDigit(s.charAt(i)) && s.charAt(i) < 128)
					i++;
				if (i < s.length() && s.charAt(i) == '.') {
					i++;
					int fracStart = i;
					while (i < s.length() && s.charAt(i) >= '0' && s.charAt(i) <= '9')
						i++;
					if (i == fracStart)
						throw new IllegalArgumentException("digit expected after '.'");
				}
				queue.add(s.substring(start, i));
				expectOperand = false;
			} else if (c == '(') {
				if (!expectOperand)
					throw new IllegalArgumentException("unexpected '(' at " + i);
				stack.push("(");
				i++;
			} else if (c == ')') {
				if (expectOperand)
					throw new IllegalArgumentException("unexpected ')' at " + i);
				while (!stack.isEmpty() && !stack.peek().equals("("))
					queue.add(stack.pop());
				if (stack.isEmpty())
					throw new IllegalArgumentException("unbalanced ')'");
				stack.pop();
				i++;
			} else if (c == '+' || c == '-' || c == '*' || c == '/') {
				if (expectOperand)
					throw new IllegalArgumentException("unexpected operator at " + i);
				String op = String.valueOf(c);
				// left-associative: pop operators of greater or equal precedence
				while (!stack.isEmpty() && isOperator(stack.peek())
						&& precedence(stack.peek()) >= precedence(op))
					queue.add(stack.pop());
				stack.push(op);
				expectOperand = true;
				i++;
			} else {
				throw new IllegalArgumentException("unknown character '" + c + "' at " + i);
			}
		}
		if (expectOperand)
			throw new IllegalArgumentException("expression is empty or ends with an operator");
		while (!stack.isEmpty()) {
			String top = stack.pop();
			if (top.equals("("))
				throw new IllegalArgumentException("unbalanced '('");
			queue.add(top);
		}
		return queue;
	}

	// Builds the Expression tree from the postfix queue.
	private static Expression build(List<String> postfix) {
		Deque<Expression> operands = new ArrayDeque<>();
		for (String t : postfix) {
			if (isOperator(t)) {
				Expression right = operands.pop();
				Expression left = operands.pop();
				switch (t) {
				case "+": operands.push(new Plus(left, right)); break;
				case "-": operands.push(new Minus(left, right)); break;
				case "*": operands.push(new Mul(left, right)); break;
				default: operands.push(new Div(left, right)); break;
				}
			} else {
				operands.push(new Number(Double.parseDouble(t)));
			}
		}
		return operands.pop();
	}
}
