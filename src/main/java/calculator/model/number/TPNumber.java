package calculator.model.number;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

public class TPNumber extends TANumber {
    private static final MathContext MC = new MathContext(40, RoundingMode.HALF_UP);

    private BigDecimal value;
    private int base;
    private int precision;

    public TPNumber(double value, int base, int precision) {
        this(BigDecimal.valueOf(value), base, precision);
    }

    public TPNumber(BigDecimal value, int base, int precision) {
        validateBase(base);
        validatePrecision(precision);
        this.value = value;
        this.base = base;
        this.precision = precision;
    }

    public TPNumber(String value, int base, int precision) {
        validateBase(base);
        validatePrecision(precision);
        this.base = base;
        this.precision = precision;
        this.value = parsePNumber(value, base);
    }

    @Override
    public TPNumber copy() {
        return new TPNumber(value, base, precision);
    }

    @Override
    public TPNumber add(TANumber other) {
        TPNumber b = cast(other);
        return new TPNumber(value.add(b.value, MC), base, precision);
    }

    @Override
    public TPNumber sub(TANumber other) {
        TPNumber b = cast(other);
        return new TPNumber(value.subtract(b.value, MC), base, precision);
    }

    @Override
    public TPNumber mul(TANumber other) {
        TPNumber b = cast(other);
        return new TPNumber(value.multiply(b.value, MC), base, precision);
    }

    @Override
    public TPNumber div(TANumber other) {
        TPNumber b = cast(other);
        if (b.isZero()) {
            throw new ArithmeticException("Деление на ноль");
        }
        return new TPNumber(value.divide(b.value, MC), base, precision);
    }

    @Override
    public TPNumber rev() {
        if (isZero()) {
            throw new ArithmeticException("Нельзя обратить ноль");
        }
        return new TPNumber(BigDecimal.ONE.divide(value, MC), base, precision);
    }

    @Override
    public TPNumber sqr() {
        return new TPNumber(value.multiply(value, MC), base, precision);
    }

    @Override
    public boolean isZero() {
        return value.compareTo(BigDecimal.ZERO) == 0;
    }

    @Override
    public boolean sameValue(TANumber other) {
        return other instanceof TPNumber b && value.compareTo(b.value) == 0;
    }

    @Override
    public String getNumberString() {
        return convertToPString(value, base, precision);
    }

    @Override
    public void setNumberString(String value) {
        this.value = parsePNumber(value, base);
    }

    @Override
    public TANumber createZeroLike() {
        return new TPNumber(BigDecimal.ZERO, base, precision);
    }

    @Override
    public TANumber withBase(int newBase) {
        return new TPNumber(value, newBase, precision);
    }

    @Override
    public int getBase() {
        return base;
    }

    @Override
    public int getPrecision() {
        return precision;
    }

    public BigDecimal getDecimalValue() {
        return value;
    }

    private TPNumber cast(TANumber other) {
        if (!(other instanceof TPNumber b)) {
            throw new IllegalArgumentException("Ожидалось p-ичное число");
        }
        return b;
    }

    public static BigDecimal parsePNumber(String source, int base) {
        validateBase(base);
        if (source == null || source.isBlank()) {
            return BigDecimal.ZERO;
        }

        String s = source.trim().toUpperCase().replace(',', '.');
        boolean negative = false;

        if (s.startsWith("-")) {
            negative = true;
            s = s.substring(1);
        } else if (s.startsWith("+")) {
            s = s.substring(1);
        }

        if (s.isBlank()) {
            return BigDecimal.ZERO;
        }

        String[] parts = s.split("\\.", -1);
        String intPart = parts.length > 0 && !parts[0].isEmpty() ? parts[0] : "0";
        String fracPart = parts.length > 1 ? parts[1] : "";

        BigInteger integerValue = BigInteger.ZERO;
        BigInteger baseBI = BigInteger.valueOf(base);

        for (char ch : intPart.toCharArray()) {
            int digit = charToDigit(ch);
            if (digit >= base) {
                throw new IllegalArgumentException("Цифра " + ch + " недопустима для основания " + base);
            }
            integerValue = integerValue.multiply(baseBI).add(BigInteger.valueOf(digit));
        }

        BigDecimal result = new BigDecimal(integerValue);
        BigDecimal factor = BigDecimal.ONE.divide(BigDecimal.valueOf(base), MC);

        for (char ch : fracPart.toCharArray()) {
            int digit = charToDigit(ch);
            if (digit >= base) {
                throw new IllegalArgumentException("Цифра " + ch + " недопустима для основания " + base);
            }
            result = result.add(BigDecimal.valueOf(digit).multiply(factor, MC), MC);
            factor = factor.divide(BigDecimal.valueOf(base), MC);
        }

        return negative ? result.negate() : result;
    }

    public static String convertToPString(BigDecimal sourceValue, int base, int precision) {
        validateBase(base);
        validatePrecision(precision);

        BigDecimal value = sourceValue;
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            return precision == 0 ? "0" : "0," + "0".repeat(precision);
        }

        boolean negative = value.signum() < 0;
        if (negative) {
            value = value.negate();
        }

        BigInteger intPart = value.setScale(0, RoundingMode.FLOOR).toBigInteger();
        BigDecimal fracPart = value.subtract(new BigDecimal(intPart), MC);

        StringBuilder integerBuilder = new StringBuilder();
        BigInteger baseBI = BigInteger.valueOf(base);

        if (intPart.equals(BigInteger.ZERO)) {
            integerBuilder.append('0');
        } else {
            while (intPart.compareTo(BigInteger.ZERO) > 0) {
                BigInteger[] divRem = intPart.divideAndRemainder(baseBI);
                integerBuilder.append(digitToChar(divRem[1].intValue()));
                intPart = divRem[0];
            }
            integerBuilder.reverse();
        }

        if (precision == 0) {
            return (negative ? "-" : "") + integerBuilder;
        }

        StringBuilder fractionBuilder = new StringBuilder();
        BigDecimal baseBD = BigDecimal.valueOf(base);

        for (int i = 0; i < precision; i++) {
            fracPart = fracPart.multiply(baseBD, MC);
            int digit = fracPart.setScale(0, RoundingMode.FLOOR).intValue();
            if (digit < 0) {
                digit = 0;
            } else if (digit >= base) {
                digit = base - 1;
            }
            fractionBuilder.append(digitToChar(digit));
            fracPart = fracPart.subtract(BigDecimal.valueOf(digit), MC);
        }

        return (negative ? "-" : "") + integerBuilder + "," + fractionBuilder;
    }

    private static void validateBase(int base) {
        if (base < 2 || base > 16) {
            throw new IllegalArgumentException("Основание должно быть в диапазоне [2..16]");
        }
    }

    private static void validatePrecision(int precision) {
        if (precision < 0) {
            throw new IllegalArgumentException("Точность должна быть >= 0");
        }
    }

    private static int charToDigit(char ch) {
        if (ch >= '0' && ch <= '9') {
            return ch - '0';
        }
        if (ch >= 'A' && ch <= 'F') {
            return 10 + ch - 'A';
        }
        throw new IllegalArgumentException("Недопустимый символ: " + ch);
    }

    private static char digitToChar(int digit) {
        if (digit >= 0 && digit <= 9) {
            return (char) ('0' + digit);
        }
        if (digit >= 10 && digit <= 15) {
            return (char) ('A' + digit - 10);
        }
        throw new IllegalArgumentException("Недопустимая цифра: " + digit);
    }
}
