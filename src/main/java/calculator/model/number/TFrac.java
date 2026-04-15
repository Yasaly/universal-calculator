package calculator.model.number;

import java.math.BigInteger;

public class TFrac extends TANumber {
    private BigInteger numerator;
    private BigInteger denominator;
    private int base;

    public TFrac(long numerator, long denominator, int base) {
        this(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator), base);
    }

    public TFrac(BigInteger numerator, BigInteger denominator, int base) {
        validateBase(base);
        if (denominator.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("Знаменатель не может быть равен нулю");
        }
        this.base = base;
        this.numerator = numerator;
        this.denominator = denominator;
        normalize();
    }

    public TFrac(String value, int base) {
        validateBase(base);
        this.base = base;
        parse(value);
    }

    @Override
    public TFrac copy() {
        return new TFrac(numerator, denominator, base);
    }

    @Override
    public TFrac add(TANumber other) {
        TFrac b = cast(other);
        BigInteger newNum = numerator.multiply(b.denominator).add(b.numerator.multiply(denominator));
        BigInteger newDen = denominator.multiply(b.denominator);
        return new TFrac(newNum, newDen, base);
    }

    @Override
    public TFrac sub(TANumber other) {
        TFrac b = cast(other);
        BigInteger newNum = numerator.multiply(b.denominator).subtract(b.numerator.multiply(denominator));
        BigInteger newDen = denominator.multiply(b.denominator);
        return new TFrac(newNum, newDen, base);
    }

    @Override
    public TFrac mul(TANumber other) {
        TFrac b = cast(other);
        return new TFrac(numerator.multiply(b.numerator), denominator.multiply(b.denominator), base);
    }

    @Override
    public TFrac div(TANumber other) {
        TFrac b = cast(other);
        if (b.numerator.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("Деление на ноль");
        }
        return new TFrac(numerator.multiply(b.denominator), denominator.multiply(b.numerator), base);
    }

    @Override
    public TFrac rev() {
        if (numerator.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("Нельзя обратить ноль");
        }
        return new TFrac(denominator, numerator, base);
    }

    @Override
    public TFrac sqr() {
        return new TFrac(numerator.multiply(numerator), denominator.multiply(denominator), base);
    }

    @Override
    public boolean isZero() {
        return numerator.equals(BigInteger.ZERO);
    }

    @Override
    public boolean sameValue(TANumber other) {
        return other instanceof TFrac b
                && numerator.equals(b.numerator)
                && denominator.equals(b.denominator);
    }

    @Override
    public String getNumberString() {
        return toBaseString(numerator, base) + "/" + toBaseString(denominator, base);
    }

    @Override
    public void setNumberString(String value) {
        parse(value);
    }

    @Override
    public TANumber createZeroLike() {
        return new TFrac(BigInteger.ZERO, BigInteger.ONE, base);
    }

    @Override
    public TANumber withBase(int newBase) {
        return new TFrac(numerator, denominator, newBase);
    }

    @Override
    public int getBase() {
        return base;
    }

    private void parse(String value) {
        String s = value == null ? "" : value.trim().toUpperCase();
        if (s.isBlank()) {
            numerator = BigInteger.ZERO;
            denominator = BigInteger.ONE;
            return;
        }

        String[] parts = s.split("/", -1);
        String left = parts.length > 0 ? parts[0].trim() : "0";
        String right = parts.length > 1 ? parts[1].trim() : "1";

        if (left.isEmpty()) {
            left = "0";
        }
        if (right.isEmpty()) {
            right = "1";
        }

        numerator = parseSignedInteger(left, base);
        denominator = parseSignedInteger(right, base);

        if (denominator.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("Знаменатель не может быть равен нулю");
        }

        normalize();
    }

    private void normalize() {
        if (denominator.signum() < 0) {
            numerator = numerator.negate();
            denominator = denominator.negate();
        }

        if (numerator.equals(BigInteger.ZERO)) {
            denominator = BigInteger.ONE;
            return;
        }

        BigInteger gcd = numerator.gcd(denominator);
        numerator = numerator.divide(gcd);
        denominator = denominator.divide(gcd);
    }

    private TFrac cast(TANumber other) {
        if (!(other instanceof TFrac b)) {
            throw new IllegalArgumentException("Ожидалась рациональная дробь");
        }
        return b;
    }

    private static void validateBase(int base) {
        if (base < 2 || base > 16) {
            throw new IllegalArgumentException("Основание должно быть в диапазоне [2..16]");
        }
    }

    private static BigInteger parseSignedInteger(String value, int base) {
        String s = value.trim().toUpperCase();
        boolean negative = false;

        if (s.startsWith("-")) {
            negative = true;
            s = s.substring(1);
        } else if (s.startsWith("+")) {
            s = s.substring(1);
        }

        if (s.isEmpty()) {
            return BigInteger.ZERO;
        }

        BigInteger result = BigInteger.ZERO;
        BigInteger baseBI = BigInteger.valueOf(base);

        for (char ch : s.toCharArray()) {
            int digit;
            if (ch >= '0' && ch <= '9') {
                digit = ch - '0';
            } else if (ch >= 'A' && ch <= 'F') {
                digit = 10 + ch - 'A';
            } else {
                throw new IllegalArgumentException("Недопустимый символ: " + ch);
            }

            if (digit >= base) {
                throw new IllegalArgumentException("Цифра " + ch + " недопустима для основания " + base);
            }

            result = result.multiply(baseBI).add(BigInteger.valueOf(digit));
        }

        return negative ? result.negate() : result;
    }

    private static String toBaseString(BigInteger value, int base) {
        if (value.equals(BigInteger.ZERO)) {
            return "0";
        }

        boolean negative = value.signum() < 0;
        BigInteger current = value.abs();
        BigInteger baseBI = BigInteger.valueOf(base);
        StringBuilder builder = new StringBuilder();

        while (current.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] divRem = current.divideAndRemainder(baseBI);
            int digit = divRem[1].intValue();
            builder.append(digit < 10 ? (char) ('0' + digit) : (char) ('A' + digit - 10));
            current = divRem[0];
        }

        if (negative) {
            builder.append('-');
        }

        return builder.reverse().toString();
    }
}
