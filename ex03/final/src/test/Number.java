package test;

/**
 * A numeric value in an arithmetic expression.
 */
public class Number implements Expression {

    private double value;

    /**
     * Creates a number expression.
     *
     * @param value the value represented by this expression
     */
    public Number(double value) {
        this.value = value;
    }

    /**
     * Returns the value of this number.
     *
     * @return the value of this expression
     */
    @Override
    public double calculate() {
        return value;
    }
}