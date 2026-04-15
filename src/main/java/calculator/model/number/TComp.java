package calculator.model.number;

public class TComp extends TANumber {
    public static final String SEPARATOR = " i* ";

    private TPNumber re;
    private TPNumber im;

    public TComp(TPNumber re, TPNumber im) {
        this.re = re.copy();
        this.im = im.copy();
    }

    public TComp(String value, int base, int precision) {
        parse(value, base, precision);
    }

    @Override
    public TComp copy() {
        return new TComp(re, im);
    }

    @Override
    public TComp add(TANumber other) {
        TComp b = cast(other);
        return new TComp(re.add(b.re), im.add(b.im));
    }

    @Override
    public TComp sub(TANumber other) {
        TComp b = cast(other);
        return new TComp(re.sub(b.re), im.sub(b.im));
    }

    @Override
    public TComp mul(TANumber other) {
        TComp b = cast(other);
        TPNumber real = re.mul(b.re).sub(im.mul(b.im));
        TPNumber imag = re.mul(b.im).add(im.mul(b.re));
        return new TComp(real, imag);
    }

    @Override
    public TComp div(TANumber other) {
        TComp b = cast(other);
        TPNumber denom = b.re.sqr().add(b.im.sqr());
        if (denom.isZero()) {
            throw new ArithmeticException("Деление на ноль");
        }

        TPNumber real = re.mul(b.re).add(im.mul(b.im)).div(denom);
        TPNumber imag = im.mul(b.re).sub(re.mul(b.im)).div(denom);
        return new TComp(real, imag);
    }

    @Override
    public TComp rev() {
        TPNumber denom = re.sqr().add(im.sqr());
        if (denom.isZero()) {
            throw new ArithmeticException("Нельзя обратить ноль");
        }

        TPNumber real = re.div(denom);
        TPNumber imag = im.mul(new TPNumber("-1", im.getBase(), im.getPrecision())).div(denom);
        return new TComp(real, imag);
    }

    @Override
    public TComp sqr() {
        return mul(this);
    }

    @Override
    public boolean isZero() {
        return re.isZero() && im.isZero();
    }

    @Override
    public boolean sameValue(TANumber other) {
        return other instanceof TComp b
                && re.sameValue(b.re)
                && im.sameValue(b.im);
    }

    @Override
    public String getNumberString() {
        String reText = re.getNumberString();
        String imText = im.getNumberString();

        if (imText.startsWith("-")) {
            return reText + " - i* " + imText.substring(1);
        }
        return reText + " + i* " + imText;
    }

    @Override
    public void setNumberString(String value) {
        parse(value, re.getBase(), re.getPrecision());
    }

    @Override
    public TANumber createZeroLike() {
        return new TComp(
                new TPNumber("0", re.getBase(), re.getPrecision()),
                new TPNumber("0", re.getBase(), re.getPrecision())
        );
    }

    @Override
    public TANumber withBase(int newBase) {
        return new TComp(
                (TPNumber) re.withBase(newBase),
                (TPNumber) im.withBase(newBase)
        );
    }

    @Override
    public int getBase() {
        return re.getBase();
    }

    @Override
    public int getPrecision() {
        return re.getPrecision();
    }

    private void parse(String source, int base, int precision) {
        String s = source == null ? "" : source.trim();
        if (s.isBlank()) {
            re = new TPNumber("0", base, precision);
            im = new TPNumber("0", base, precision);
            return;
        }

        String normalized = s.replace("I*", "i*").replace("i *", "i*").replace("I *", "i*");
        int idx = normalized.indexOf("i*");

        if (idx < 0) {
            re = new TPNumber(normalized, base, precision);
            im = new TPNumber("0", base, precision);
            return;
        }

        String left = normalized.substring(0, idx).trim();
        String right = normalized.substring(idx + 2).trim();
        String imagSign = "";

        if (left.endsWith("+")) {
            left = left.substring(0, left.length() - 1).trim();
        } else if (left.endsWith("-")) {
            left = left.substring(0, left.length() - 1).trim();
            imagSign = "-";
        }

        if (left.isEmpty()) {
            left = "0";
        }
        if (right.isEmpty()) {
            right = "0";
        }
        if (!imagSign.isEmpty() && !right.startsWith("-") && !right.startsWith("+")) {
            right = imagSign + right;
        }

        re = new TPNumber(left, base, precision);
        im = new TPNumber(right, base, precision);
    }

    private TComp cast(TANumber other) {
        if (!(other instanceof TComp b)) {
            throw new IllegalArgumentException("Ожидалось комплексное число");
        }
        return b;
    }
}
