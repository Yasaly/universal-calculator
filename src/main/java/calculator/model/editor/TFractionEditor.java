package calculator.model.editor;

public class TFractionEditor extends TAEditor {
    private String text = "0";

    @Override
    public boolean isZero() {
        String s = text.startsWith("-") ? text.substring(1) : text;
        String numerator = s.contains("/") ? s.substring(0, s.indexOf('/')) : s;
        if (numerator.isEmpty()) {
            return true;
        }
        for (char ch : numerator.toCharArray()) {
            if (ch != '0') {
                return false;
            }
        }
        return true;
    }

    @Override
    public String addSign() {
        if (isZero()) {
            text = text.contains("/") ? "0/" + denominatorPart(text) : "0";
        } else if (text.startsWith("-")) {
            text = text.substring(1);
        } else {
            text = "-" + text;
        }
        normalize();
        return text;
    }

    @Override
    public String addDigit(int digit) {
        char ch = toDigitChar(digit);

        if ("0".equals(text)) {
            text = String.valueOf(ch);
        } else if ("-0".equals(text)) {
            text = "-" + ch;
        } else {
            text += ch;
        }

        normalize();
        return text;
    }

    @Override
    public String addZero() {
        if ("0".equals(text)) {
            return text;
        }
        text += "0";
        normalize();
        return text;
    }

    @Override
    public String addPrimarySeparator() {
        if (!text.contains("/")) {
            text += "/";
        }
        normalize();
        return text;
    }

    @Override
    public String addSecondarySeparator() {
        return text;
    }

    @Override
    public String backspace() {
        if (text.length() <= 1 || "-".equals(text)) {
            text = "0";
            return text;
        }

        text = text.substring(0, text.length() - 1);
        normalize();
        return text;
    }

    @Override
    public String clear() {
        text = "0";
        return text;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public void setText(String text) {
        this.text = text == null || text.isBlank() ? "0" : text.trim().toUpperCase();
        normalize();
    }

    @Override
    public String getPrimarySeparatorLabel() {
        return "/";
    }

    @Override
    public String getSecondarySeparatorLabel() {
        return "";
    }

    private void normalize() {
        text = text.trim().toUpperCase();

        boolean negative = text.startsWith("-");
        String body = negative ? text.substring(1) : text;

        if (body.isEmpty()) {
            body = "0";
        }

        String[] parts = body.split("/", -1);
        String left = parts.length > 0 ? parts[0] : "0";
        String right = parts.length > 1 ? parts[1] : null;

        if (left.isEmpty()) {
            left = "0";
        }
        left = stripLeadingZeros(left);

        if (right == null) {
            body = left;
        } else {
            if (!right.isEmpty()) {
                right = stripLeadingZeros(right);
            }
            body = left + "/" + right;
        }

        if (body.equals("0") || body.equals("0/")) {
            negative = false;
        }

        text = (negative ? "-" : "") + body;
    }

    private String denominatorPart(String source) {
        int idx = source.indexOf('/');
        return idx >= 0 ? source.substring(idx + 1) : "";
    }

    private String stripLeadingZeros(String value) {
        int idx = 0;
        while (idx < value.length() - 1 && value.charAt(idx) == '0') {
            idx++;
        }
        return value.substring(idx);
    }

    private char toDigitChar(int digit) {
        if (digit >= 0 && digit <= 9) {
            return (char) ('0' + digit);
        }
        if (digit >= 10 && digit <= 15) {
            return (char) ('A' + digit - 10);
        }
        throw new IllegalArgumentException("Недопустимая цифра: " + digit);
    }
}
