package calculator.model.memory;

import calculator.model.number.TANumber;

public class TMemory {
    private final TANumber defaultValue;
    private TANumber number;
    private TMemoryState state;

    public TMemory(TANumber defaultValue) {
        if (defaultValue == null) {
            throw new IllegalArgumentException("Значение по умолчанию не может быть null");
        }
        this.defaultValue = defaultValue.copy();
        clear();
    }

    public void store(TANumber value) {
        if (value == null) {
            throw new IllegalArgumentException("Сохраняемое значение не может быть null");
        }
        number = value.copy();
        state = TMemoryState.ON;
    }

    public TANumber get() {
        return number.copy();
    }

    public void add(TANumber value) {
        if (value == null) {
            throw new IllegalArgumentException("Добавляемое значение не может быть null");
        }
        number = number.add(value);
        state = TMemoryState.ON;
    }

    public void clear() {
        number = defaultValue.copy();
        state = TMemoryState.OFF;
    }

    public TMemoryState getState() {
        return state;
    }

    public String getStateString() {
        return state == TMemoryState.ON ? "On" : "Off";
    }
}
