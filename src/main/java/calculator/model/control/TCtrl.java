package calculator.model.control;

import calculator.model.editor.TAEditor;
import calculator.model.editor.TComplexEditor;
import calculator.model.editor.TFractionEditor;
import calculator.model.editor.TPNumberEditor;
import calculator.model.memory.TMemory;
import calculator.model.memory.TMemoryCommand;
import calculator.model.number.TANumber;
import calculator.model.number.TComp;
import calculator.model.number.TFrac;
import calculator.model.number.TPNumber;
import calculator.model.processor.TFunction;
import calculator.model.processor.TOperation;
import calculator.model.processor.TProc;

public class TCtrl {
    private TAEditor editor;
    private TProc processor;
    private TMemory memory;
    private final TClipboard clipboard = new TClipboard();

    private NumberMode mode;
    private int base;
    private int precision;

    private TCtrlState state;
    private TANumber number;
    private TOperation lastOperation;
    private TANumber lastRightOperand;
    private String lastError = "";

    public TCtrl(int base, int precision, NumberMode mode) {
        this.base = base;
        this.precision = precision;
        switchMode(mode);
    }

    public void switchMode(NumberMode mode) {
        this.mode = mode;
        this.editor = createEditor(mode);
        TANumber zero = createZeroNumber(mode, base, precision);
        this.processor = new TProc(zero);
        this.memory = new TMemory(zero);
        this.number = zero.copy();
        this.state = TCtrlState.START;
        this.lastOperation = TOperation.NONE;
        this.lastRightOperand = zero.copy();
        this.lastError = "";
        editor.clear();
    }

    public void setBase(int newBase) {
        if (newBase < 2 || newBase > 16) {
            throw new IllegalArgumentException("Основание должно быть в диапазоне [2..16]");
        }

        TANumber current;
        try {
            current = createNumberFromEditor();
        } catch (Exception ignored) {
            current = number.copy();
        }

        base = newBase;
        number = current.withBase(newBase);
        editor = createEditor(mode);
        editor.setText(number.getNumberString());

        TANumber zero = createZeroNumber(mode, base, precision);
        processor = new TProc(zero);
        memory = new TMemory(zero);

        state = TCtrlState.VAL_DONE;
        lastOperation = TOperation.NONE;
        lastRightOperand = zero.copy();
        lastError = "";
    }

    public void setPrecision(int precision) {
        if (precision < 0) {
            throw new IllegalArgumentException("Точность должна быть >= 0");
        }
        this.precision = precision;
        switchMode(mode);
    }

    public String executeEditorCommand(int command) {
        try {
            lastError = "";

            boolean startNewInput =
                    state == TCtrlState.START
                            || state == TCtrlState.EXP_DONE
                            || state == TCtrlState.FUN_DONE
                            || state == TCtrlState.VAL_DONE
                            || state == TCtrlState.ERROR;

            boolean isInputCommand =
                    (command >= 1 && command <= 15)
                            || command == TAEditor.CMD_ADD_ZERO
                            || command == TAEditor.CMD_ADD_PRIMARY_SEPARATOR
                            || command == TAEditor.CMD_ADD_SECONDARY_SEPARATOR;

            if (startNewInput && isInputCommand) {
                editor.clear();
            }

            String result = editor.edit(command);
            number = createNumberFromEditor();
            state = TCtrlState.EDITING;
            return result;
        } catch (Exception e) {
            return fail(e);
        }
    }

    public String executeOperation(TOperation operation) {
        try {
            lastError = "";
            TANumber current = createNumberFromEditor();
            TOperation pending = processor.readOperation();

            switch (state) {
                case OP_CHANGE -> {
                    processor.writeOperation(operation);
                    state = TCtrlState.OP_CHANGE;
                    return processor.readLeftOperand().getNumberString();
                }
                case EDITING, FUN_DONE, VAL_DONE -> {
                    if (pending != TOperation.NONE) {
                        processor.writeRightOperand(current);
                        processor.executeOperation();
                        number = processor.readLeftOperand();
                        editor.setText(number.getNumberString());
                    } else {
                        processor.writeLeftOperand(current);
                        number = current.copy();
                    }
                }
                case START, ERROR, EXP_DONE -> {
                    processor.writeLeftOperand(current);
                    number = current.copy();
                }
            }

            processor.writeOperation(operation);
            editor.clear();
            state = TCtrlState.OP_CHANGE;
            return number.getNumberString();
        } catch (Exception e) {
            return fail(e);
        }
    }

    public String executeFunction(TFunction function) {
        try {
            lastError = "";
            TANumber current = createNumberFromEditor();
            processor.writeRightOperand(current);
            processor.executeFunction(function);

            number = processor.readRightOperand();
            editor.setText(number.getNumberString());
            state = TCtrlState.FUN_DONE;
            return number.getNumberString();
        } catch (Exception e) {
            return fail(e);
        }
    }

    public String calculateExpression() {
        try {
            lastError = "";
            TOperation pending = processor.readOperation();
            TANumber current = createNumberFromEditor();

            if (pending == TOperation.NONE) {
                number = current.copy();
                editor.setText(number.getNumberString());
                state = TCtrlState.EXP_DONE;
                return number.getNumberString();
            }

            TANumber rightOperand;

            if (state == TCtrlState.OP_CHANGE) {
                rightOperand = processor.readLeftOperand();
            } else if (state == TCtrlState.EXP_DONE) {
                if (lastOperation == TOperation.NONE) {
                    return processor.readLeftOperand().getNumberString();
                }
                processor.writeOperation(lastOperation);
                rightOperand = lastRightOperand.copy();
            } else {
                rightOperand = current.copy();
            }

            processor.writeRightOperand(rightOperand);
            processor.executeOperation();

            number = processor.readLeftOperand();
            editor.setText(number.getNumberString());

            lastOperation = processor.readOperation();
            lastRightOperand = rightOperand.copy();
            state = TCtrlState.EXP_DONE;
            return number.getNumberString();
        } catch (Exception e) {
            return fail(e);
        }
    }

    public String resetAll() {
        lastError = "";
        editor.clear();
        processor.resetProcessor();
        clipboard.clear();

        TANumber zero = createZeroNumber(mode, base, precision);
        number = zero.copy();
        state = TCtrlState.START;
        lastOperation = TOperation.NONE;
        lastRightOperand = zero.copy();
        return editor.getText();
    }

    public String executeMemoryCommand(TMemoryCommand command) {
        try {
            lastError = "";
            switch (command) {
                case STORE -> memory.store(createNumberFromEditor());
                case LOAD -> {
                    number = memory.get();
                    editor.setText(number.getNumberString());
                    state = TCtrlState.VAL_DONE;
                }
                case ADD -> memory.add(createNumberFromEditor());
                case CLEAR -> memory.clear();
            }
            return editor.getText();
        } catch (Exception e) {
            return fail(e);
        }
    }

    public String executeClipboardCommand(TClipboardCommand command) {
        try {
            lastError = "";
            return switch (command) {
                case COPY -> clipboard.copyFrom(editor.getText());
                case PASTE -> {
                    editor.setText(clipboard.pasteTo());
                    number = createNumberFromEditor();
                    state = TCtrlState.VAL_DONE;
                    yield editor.getText();
                }
                case CLEAR -> {
                    clipboard.clear();
                    yield "";
                }
            };
        } catch (Exception e) {
            return fail(e);
        }
    }

    public String getDisplay() {
        return editor.getText();
    }

    public String getMemoryState() {
        return memory.getStateString();
    }

    public String getClipboardValue() {
        return clipboard.getValue();
    }

    public String getStatusText() {
        return lastError.isBlank() ? "OK" : lastError;
    }

    public NumberMode getMode() {
        return mode;
    }

    public int getBase() {
        return base;
    }

    public int getPrecision() {
        return precision;
    }

    public TCtrlState getState() {
        return state;
    }

    public boolean isDigitAllowed(int digit) {
        return digit >= 0 && digit < base;
    }

    public String getPrimarySeparatorLabel() {
        return editor.getPrimarySeparatorLabel();
    }

    public String getSecondarySeparatorLabel() {
        return editor.getSecondarySeparatorLabel();
    }

    public String getHelpText() {
        return switch (mode) {
            case PNUMBER -> "Режим p-ичных чисел: вводите число с разделителем ',' и выбирайте основание от 2 до 16.";
            case FRACTION -> "Режим дробей: используйте формат числитель/знаменатель. Основание от 2 до 16 применяется и к числителю, и к знаменателю.";
            case COMPLEX -> "Режим комплексных чисел: используйте формат Re i* Im. Для действительной и мнимой частей доступен разделитель ','.";
        };
    }

    private TAEditor createEditor(NumberMode mode) {
        return switch (mode) {
            case PNUMBER -> new TPNumberEditor();
            case FRACTION -> new TFractionEditor();
            case COMPLEX -> new TComplexEditor();
        };
    }

    private TANumber createZeroNumber(NumberMode mode, int base, int precision) {
        return switch (mode) {
            case PNUMBER -> new TPNumber("0", base, precision);
            case FRACTION -> new TFrac("0", base);
            case COMPLEX -> new TComp("0 i* 0", base, precision);
        };
    }

    private TANumber createNumberFromEditor() {
        String value = editor.getText();
        return switch (mode) {
            case PNUMBER -> new TPNumber(value, base, precision);
            case FRACTION -> new TFrac(value, base);
            case COMPLEX -> new TComp(value, base, precision);
        };
    }

    private String fail(Exception e) {
        state = TCtrlState.ERROR;
        lastError = e.getMessage() == null || e.getMessage().isBlank() ? "Ошибка" : e.getMessage();
        return "Error";
    }
}
