package test;

/**
 * Multiplies the values of two expressions.
 */
public class Mul extends BinaryExpression {

    /**
     * Creates a multiplication expression.
     *
     * @param left the left operand
     * @param right the right operand
     */
    public Mul(Expression left, Expression right) {
        super(left, right);
    }

    /**
     * Multiplies the values of the left and right expressions.
     *
     * @return the result of the multiplication
     */
    @Override
    public double calculate() {
        return left.calculate() * right.calculate();
    }
}