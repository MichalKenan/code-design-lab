package test;

/**
 * Subtracts the right expression from the left expression.
 */
public class Minus extends BinaryExpression {

    /**
     * Creates a subtraction expression.
     *
     * @param left the left operand
     * @param right the right operand
     */
    public Minus(Expression left, Expression right) {
        super(left, right);
    }

    /**
     * Subtracts the right value from the left value.
     *
     * @return the result of the subtraction
     */
    @Override
    public double calculate() {
        return left.calculate() - right.calculate();
    }
}