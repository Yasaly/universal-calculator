package calculator.model.editor;

public class TComplexEditor extends TAEditor {
    private final TPNumberEditor realEditor = new TPNumberEditor();
    private final TPNumberEditor imagEditor = new TPNumberEditor();

    private boolean separatorUsed = false;
    private boolean editImaginaryPart = false;

    @Override
    public boolean isZero() {
        return realEditor.isZero() && (!separatorUsed || imagEditor.isZero());
    }

    @Override
    public String addSign() {
        activeEditor().addSign();
        return getText();
    }

    @Override
    public String addDigit(int digit) {
        activeEditor().addDigit(digit);
        return getText();
    }

    @Override
    public String addZero() {
        activeEditor().addZero();
        return getText();
    }

    @Override
    public String addPrimarySeparator() {
        activeEditor().addPrimarySeparator();
        return getText();
    }

    @Override
    public String addSecondarySeparator() {
        separatorUsed = true;
        editImaginaryPart = true;
        return getText();
    }

    @Override
    public String backspace() {
        if (separatorUsed) {
            if (!imagEditor.getText().equals("0")) {
                imagEditor.backspace();
            } else {
                separatorUsed = false;
                editImaginaryPart = false;
                imagEditor.clear();
            }
            return getText();
        }

        realEditor.backspace();
        return getText();
    }

    @Override
    public String clear() {
        realEditor.clear();
        imagEditor.clear();
        separatorUsed = false;
        editImaginaryPart = false;
        return getText();
    }

    @Override
    public String getText() {
        if (!separatorUsed) {
            return realEditor.getText();
        }

        String reText = realEditor.getText();
        String imText = imagEditor.getText();

        if (imText.startsWith("-")) {
            return reText + " - i* " + imText.substring(1);
        }
        return reText + " + i* " + imText;
    }

    @Override
    public void setText(String text) {
        String value = text == null ? "" : text.trim().toUpperCase();
        int idx = value.indexOf("I*");
        if (idx < 0) {
            realEditor.setText(value.isBlank() ? "0" : value);
            imagEditor.clear();
            separatorUsed = false;
            editImaginaryPart = false;
            return;
        }

        String left = value.substring(0, idx).trim();
        String right = value.substring(idx + 2).trim();

        if (left.endsWith("+")) {
            left = left.substring(0, left.length() - 1).trim();
        } else if (left.endsWith("-")) {
            left = left.substring(0, left.length() - 1).trim();
            if (!right.startsWith("-") && !right.startsWith("+")) {
                right = "-" + right;
            }
        }

        realEditor.setText(left.isBlank() ? "0" : left);
        imagEditor.setText(right.isBlank() ? "0" : right);
        separatorUsed = true;
        editImaginaryPart = true;
    }

    @Override
    public String getPrimarySeparatorLabel() {
        return ",";
    }

    @Override
    public String getSecondarySeparatorLabel() {
        return "i*";
    }

    private TPNumberEditor activeEditor() {
        return separatorUsed && editImaginaryPart ? imagEditor : realEditor;
    }
}
