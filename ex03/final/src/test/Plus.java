package test;

/**
 * Adds the values of two expressions.
 */
public class Plus extends BinaryExpression {

    /**
     * Creates an addition expression.
     *
     * @param left the left operand
     * @param right the right operand
     */
    public Plus(Expression left, Expression right) {
        super(left, right);
    }

    /**
     * Adds the values of the left and right expressions.
     *
     * @return the result of the addition
     */
    @Override
    public double calculate() {
        return left.calculate() + right.calculate();
    }
}