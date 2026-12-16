package test;

import java.util.ArrayDeque;
import java.util.Deque;

public class Q3 {

	public static double calc(String expression) {
		Deque<String> queue = toPostfix(expression);
		return build(queue).calculate();
	}

	private static boolean isOperator(char c) {
		return c == '+' || c == '-' || c == '*' || c == '/';
	}

	private static int precedence(String op) {
		return (op.equals("*") || op.equals("/")) ? 2 : 1;
	}

	// Shunting Yard: infix -> postfix queue (operands and operators, left to right).
	private static Deque<String> toPostfix(String s) {
		Deque<String> queue = new ArrayDeque<>();
		Deque<String> stack = new ArrayDeque<>();
		int i = 0;
		while (i < s.length()) {
			char c = s.charAt(i);
			if (Character.isWhitespace(c)) {
				i++;
			} else if (Character.isDigit(c) || c == '.') {
				int start = i;
				while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.'))
					i++;
				queue.addLast(s.substring(start, i));
			} else if (isOperator(c)) {
				String op = String.valueOf(c);
				// pop operators of greater or equal precedence (left associativity)
				while (!stack.isEmpty() && !stack.peek().equals("(") && precedence(stack.peek()) >= precedence(op))
					queue.addLast(stack.pop());
				stack.push(op);
				i++;
			} else if (c == '(') {
				stack.push("(");
				i++;
			} else if (c == ')') {
				while (!stack.isEmpty() && !stack.peek().equals("("))
					queue.addLast(stack.pop());
				if (stack.isEmpty())
					throw new IllegalArgumentException("Mismatched parentheses");
				stack.pop(); // discard "("
				i++;
			} else {
				throw new IllegalArgumentException("Unexpected character: " + c);
			}
		}
		while (!stack.isEmpty()) {
			String top = stack.pop();
			if (top.equals("("))
				throw new IllegalArgumentException("Mismatched parentheses");
			queue.addLast(top);
		}
		return queue;
	}

	// Evaluate postfix by building Expression objects.
	private static Expression build(Deque<String> queue) {
		Deque<Expression> operands = new ArrayDeque<>();
		for (String token : queue) {
			if (token.length() == 1 && isOperator(token.charAt(0))) {
				if (operands.size() < 2)
					throw new IllegalArgumentException("Malformed expression");
				Expression right = operands.pop();
				Expression left = operands.pop();
				switch (token.charAt(0)) {
				case '+': operands.push(new Plus(left, right)); break;
				case '-': operands.push(new Minus(left, right)); break;
				case '*': operands.push(new Mul(left, right)); break;
				default: operands.push(new Div(left, right)); break;
				}
			} else {
				operands.push(new Number(Double.parseDouble(token)));
			}
		}
		if (operands.size() != 1)
			throw new IllegalArgumentException("Malformed expression");
		return operands.pop();
	}
}
