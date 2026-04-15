package calculator.model.number;

public abstract class TANumber {
    public abstract TANumber copy();
    public abstract TANumber add(TANumber other);
    public abstract TANumber sub(TANumber other);
    public abstract TANumber mul(TANumber other);
    public abstract TANumber div(TANumber other);
    public abstract TANumber rev();
    public abstract TANumber sqr();
    public abstract boolean isZero();
    public abstract boolean sameValue(TANumber other);
    public abstract String getNumberString();
    public abstract void setNumberString(String value);
    public abstract TANumber createZeroLike();
    public abstract TANumber withBase(int newBase);

    public int getBase() {
        return 10;
    }

    public int getPrecision() {
        return 0;
    }

    @Override
    public String toString() {
        return getNumberString();
    }
}
