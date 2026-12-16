package test;

/**
 * Divides the value of the left expression by the right expression.
 */
public class Div extends BinaryExpression {

    /**
     * Creates a division expression.
     *
     * @param left the left operand
     * @param right the right operand
     */
    public Div(Expression left, Expression right) {
        super(left, right);
    }

    /**
     * Divides the left value by the right value.
     *
     * @return the result of the division
     */
    @Override
    public double calculate() {
        return left.calculate() / right.calculate();
    }
}