package test;

/**
 * A base class for expressions with a left and a right operand.
 */
public abstract class BinaryExpression implements Expression {

    protected Expression left;
    protected Expression right;

    /**
     * Creates an expression with two operands.
     *
     * @param left the left operand
     * @param right the right operand
     */
    public BinaryExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }
}