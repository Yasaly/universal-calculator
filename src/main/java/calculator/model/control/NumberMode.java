package calculator.model.control;

public enum NumberMode {
    PNUMBER("P-ичные"),
    FRACTION("Дроби"),
    COMPLEX("Комплексные");

    private final String title;

    NumberMode(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
