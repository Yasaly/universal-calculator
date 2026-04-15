package calculator.model.processor;

import calculator.model.number.TANumber;

public class TProc {
    private final TANumber defaultValue;

    private TANumber leftOperandResult;
    private TANumber rightOperand;
    private TOperation operation;

    public TProc(TANumber defaultValue) {
        if (defaultValue == null) {
            throw new IllegalArgumentException("Значение по умолчанию не может быть null");
        }
        this.defaultValue = defaultValue.copy();
        resetProcessor();
    }

    public void resetProcessor() {
        leftOperandResult = defaultValue.copy();
        rightOperand = defaultValue.copy();
        operation = TOperation.NONE;
    }

    public void resetOperation() {
        operation = TOperation.NONE;
    }

    public void executeOperation() {
        switch (operation) {
            case NONE -> {
            }
            case ADD -> leftOperandResult = leftOperandResult.add(rightOperand);
            case SUB -> leftOperandResult = leftOperandResult.sub(rightOperand);
            case MUL -> leftOperandResult = leftOperandResult.mul(rightOperand);
            case DIV -> leftOperandResult = leftOperandResult.div(rightOperand);
        }
    }

    public void executeFunction(TFunction function) {
        if (function == null) {
            throw new IllegalArgumentException("Функция не может быть null");
        }
        switch (function) {
            case REV -> rightOperand = rightOperand.rev();
            case SQR -> rightOperand = rightOperand.sqr();
        }
    }

    public TANumber readLeftOperand() {
        return leftOperandResult.copy();
    }

    public TANumber readRightOperand() {
        return rightOperand.copy();
    }

    public void writeLeftOperand(TANumber value) {
        if (value == null) {
            throw new IllegalArgumentException("Левый операнд не может быть null");
        }
        leftOperandResult = value.copy();
    }

    public void writeRightOperand(TANumber value) {
        if (value == null) {
            throw new IllegalArgumentException("Правый операнд не может быть null");
        }
        rightOperand = value.copy();
    }

    public TOperation readOperation() {
        return operation;
    }

    public void writeOperation(TOperation operation) {
        if (operation == null) {
            throw new IllegalArgumentException("Операция не может быть null");
        }
        this.operation = operation;
    }
}
