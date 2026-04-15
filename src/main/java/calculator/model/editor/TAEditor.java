package calculator.model.editor;

public abstract class TAEditor {
    public static final int CMD_TOGGLE_SIGN = -1;
    public static final int CMD_ADD_PRIMARY_SEPARATOR = -2;
    public static final int CMD_ADD_ZERO = -3;
    public static final int CMD_BACKSPACE = -4;
    public static final int CMD_CLEAR = -5;
    public static final int CMD_ADD_SECONDARY_SEPARATOR = -6;

    public abstract boolean isZero();
    public abstract String addSign();
    public abstract String addDigit(int digit);
    public abstract String addZero();
    public abstract String addPrimarySeparator();
    public abstract String addSecondarySeparator();
    public abstract String backspace();
    public abstract String clear();
    public abstract String getText();
    public abstract void setText(String text);
    public abstract String getPrimarySeparatorLabel();
    public abstract String getSecondarySeparatorLabel();

    public String edit(int command) {
        if (command >= 1 && command <= 15) {
            return addDigit(command);
        }

        return switch (command) {
            case CMD_TOGGLE_SIGN -> addSign();
            case CMD_ADD_PRIMARY_SEPARATOR -> addPrimarySeparator();
            case CMD_ADD_ZERO -> addZero();
            case CMD_BACKSPACE -> backspace();
            case CMD_CLEAR -> clear();
            case CMD_ADD_SECONDARY_SEPARATOR -> addSecondarySeparator();
            default -> throw new IllegalArgumentException("Неизвестная команда редактора: " + command);
        };
    }
}
