package calculator.ui;

import calculator.model.control.NumberMode;
import calculator.model.control.TClipboardCommand;
import calculator.model.control.TCtrl;
import calculator.model.editor.TAEditor;
import calculator.model.memory.TMemoryCommand;
import calculator.model.processor.TFunction;
import calculator.model.processor.TOperation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;

public class CalculatorPane extends BorderPane {
    private final TCtrl ctrl = new TCtrl(10, 6, NumberMode.PNUMBER);

    private final TextField displayField = new TextField();
    private final Label modeLabel = new Label();
    private final Label memoryLabel = new Label();
    private final Label clipboardLabel = new Label();
    private final Label statusLabel = new Label();

    private final ComboBox<Integer> baseSelector = new ComboBox<>();
    private final Map<Integer, Button> digitButtons = new LinkedHashMap<>();

    private final Button primarySeparatorButton = new Button();
    private final Button secondarySeparatorButton = new Button();

    public CalculatorPane() {
        setPadding(new Insets(12));
        setTop(createTopContainer());
        setCenter(createMainPanel());
        setBottom(createBottomPanel());

        refreshView();
        setupKeyboardHandlers();
        setFocusTraversable(true);
    }

    public void requestFocusForKeyboard() {
        requestFocus();
    }

    private VBox createTopContainer() {
        VBox box = new VBox(8, createMenuBar(), createTopPanel());
        box.setPadding(new Insets(0, 0, 12, 0));
        return box;
    }

    private MenuBar createMenuBar() {
        Menu editMenu = new Menu("Правка");
        MenuItem copyItem = new MenuItem("Копировать");
        copyItem.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        copyItem.setOnAction(e -> copyValue());

        MenuItem pasteItem = new MenuItem("Вставить");
        pasteItem.setAccelerator(new KeyCodeCombination(KeyCode.V, KeyCombination.CONTROL_DOWN));
        pasteItem.setOnAction(e -> pasteValue());

        editMenu.getItems().addAll(copyItem, pasteItem);

        Menu modeMenu = new Menu("Режим");
        MenuItem pItem = new MenuItem("P-ичные числа");
        pItem.setOnAction(e -> switchMode(NumberMode.PNUMBER));

        MenuItem fItem = new MenuItem("Рациональные дроби");
        fItem.setOnAction(e -> switchMode(NumberMode.FRACTION));

        MenuItem cItem = new MenuItem("Комплексные числа");
        cItem.setOnAction(e -> switchMode(NumberMode.COMPLEX));

        modeMenu.getItems().addAll(pItem, fItem, cItem);

        Menu settingsMenu = new Menu("Настройка");
        Menu baseMenu = new Menu("Основание системы счисления");
        for (int i = 2; i <= 16; i++) {
            final int selectedBase = i;
            MenuItem item = new MenuItem(Integer.toString(i));
            item.setOnAction(e -> {
                baseSelector.setValue(selectedBase);
                ctrl.setBase(selectedBase);
                refreshView();
                requestFocus();
            });
            baseMenu.getItems().add(item);
        }
        settingsMenu.getItems().add(baseMenu);

        Menu helpMenu = new Menu("Справка");
        MenuItem helpItem = new MenuItem("Как пользоваться");
        helpItem.setOnAction(e -> showHelpDialog());

        MenuItem aboutItem = new MenuItem("О программе");
        aboutItem.setOnAction(e -> showAboutDialog());

        helpMenu.getItems().addAll(helpItem, aboutItem);

        return new MenuBar(editMenu, modeMenu, settingsMenu, helpMenu);
    }

    private VBox createTopPanel() {
        displayField.setEditable(false);
        displayField.setFocusTraversable(false);
        displayField.setPrefHeight(56);
        displayField.setStyle("-fx-font-size: 22px; -fx-alignment: center-right;");

        modeLabel.setStyle("-fx-font-size: 14px;");
        memoryLabel.setStyle("-fx-font-size: 14px;");
        clipboardLabel.setStyle("-fx-font-size: 14px;");
        statusLabel.setStyle("-fx-font-size: 14px;");

        return new VBox(8, displayField, modeLabel, memoryLabel, clipboardLabel, statusLabel);
    }

    private VBox createMainPanel() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);

        for (int i = 0; i < 5; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setHgrow(Priority.ALWAYS);
            cc.setFillWidth(true);
            grid.getColumnConstraints().add(cc);
        }

        grid.add(createActionButton("MC", this::memoryClear, "Очистить память"), 0, 0);
        grid.add(createActionButton("MR", this::memoryLoad, "Извлечь значение из памяти"), 1, 0);
        grid.add(createActionButton("MS", this::memoryStore, "Сохранить значение в память"), 2, 0);
        grid.add(createActionButton("M+", this::memoryAdd, "Добавить текущее значение к памяти"), 3, 0);
        grid.add(createActionButton("C", this::resetAll, "Сброс калькулятора"), 4, 0);

        grid.add(createActionButton("Copy", this::copyValue, "Копировать текущее значение"), 0, 1);
        grid.add(createActionButton("Paste", this::pasteValue, "Вставить значение"), 1, 1);
        grid.add(createActionButton("⌫", () -> editorCommand(TAEditor.CMD_BACKSPACE), "Удалить символ справа"), 2, 1);
        grid.add(createActionButton("±", () -> editorCommand(TAEditor.CMD_TOGGLE_SIGN), "Изменить знак"), 3, 1);
        grid.add(createActionButton("Sqr", () -> functionCommand(TFunction.SQR), "Квадрат числа"), 4, 1);

        grid.add(createDigitButton("A", 10), 0, 2);
        grid.add(createDigitButton("B", 11), 1, 2);
        grid.add(createDigitButton("C", 12), 2, 2);
        grid.add(createActionButton("/", () -> operationCommand(TOperation.DIV), "Деление"), 3, 2);
        grid.add(createActionButton("Rev", () -> functionCommand(TFunction.REV), "Обратное число"), 4, 2);

        grid.add(createDigitButton("D", 13), 0, 3);
        grid.add(createDigitButton("E", 14), 1, 3);
        grid.add(createDigitButton("F", 15), 2, 3);
        grid.add(createActionButton("*", () -> operationCommand(TOperation.MUL), "Умножение"), 3, 3);
        grid.add(createActionButton("=", this::calculate, "Вычислить выражение"), 4, 3);

        grid.add(createDigitButton("7", 7), 0, 4);
        grid.add(createDigitButton("8", 8), 1, 4);
        grid.add(createDigitButton("9", 9), 2, 4);
        grid.add(createActionButton("-", () -> operationCommand(TOperation.SUB), "Вычитание"), 3, 4);
        grid.add(configureDynamicButton(primarySeparatorButton, this::primarySeparatorCommand), 4, 4);

        grid.add(createDigitButton("4", 4), 0, 5);
        grid.add(createDigitButton("5", 5), 1, 5);
        grid.add(createDigitButton("6", 6), 2, 5);
        grid.add(createActionButton("+", () -> operationCommand(TOperation.ADD), "Сложение"), 3, 5);
        grid.add(configureDynamicButton(secondarySeparatorButton, this::secondarySeparatorCommand), 4, 5);

        grid.add(createDigitButton("1", 1), 0, 6);
        grid.add(createDigitButton("2", 2), 1, 6);
        grid.add(createDigitButton("3", 3), 2, 6);
        grid.add(createActionButton("CE", () -> editorCommand(TAEditor.CMD_CLEAR), "Очистить только текущий ввод"), 3, 6);

        grid.add(createDigitButton("0", 0), 0, 7);

        VBox wrapper = new VBox(grid);
        VBox.setVgrow(grid, Priority.ALWAYS);
        return wrapper;
    }

    private HBox createBottomPanel() {
        Label helpLabel = new Label("Клавиши: 0-9, A-F, + - * /, Enter/=, Backspace, Delete, Esc, Ctrl+C, Ctrl+V");

        for (int i = 2; i <= 16; i++) {
            baseSelector.getItems().add(i);
        }
        baseSelector.setPrefWidth(140);
        baseSelector.setOnAction(e -> {
            Integer value = baseSelector.getValue();
            if (value != null) {
                ctrl.setBase(value);
                refreshView();
                requestFocus();
            }
        });

        HBox box = new HBox(12, helpLabel, new Label("Основание:"), baseSelector);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(12, 0, 0, 0));
        HBox.setHgrow(helpLabel, Priority.ALWAYS);
        return box;
    }

    private Button createActionButton(String text, Runnable action, String tooltipText) {
        Button button = createButton(text, action);
        Tooltip.install(button, new Tooltip(tooltipText));
        return button;
    }

    private Button configureDynamicButton(Button button, Runnable action) {
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(48);
        button.setOnAction(e -> {
            action.run();
            requestFocus();
        });
        return button;
    }

    private Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(48);
        button.setOnAction(e -> {
            action.run();
            requestFocus();
        });
        return button;
    }

    private Button createDigitButton(String text, int digit) {
        Button button = createButton(text, () -> {
            if (digit == 0) {
                editorCommand(TAEditor.CMD_ADD_ZERO);
            } else {
                digitCommand(digit);
            }
        });
        Tooltip.install(button, new Tooltip("Добавить цифру " + text));
        digitButtons.put(digit, button);
        return button;
    }

    private void digitCommand(int digit) {
        ctrl.executeEditorCommand(digit);
        refreshView();
    }

    private void editorCommand(int command) {
        ctrl.executeEditorCommand(command);
        refreshView();
    }

    private void primarySeparatorCommand() {
        editorCommand(TAEditor.CMD_ADD_PRIMARY_SEPARATOR);
    }

    private void secondarySeparatorCommand() {
        editorCommand(TAEditor.CMD_ADD_SECONDARY_SEPARATOR);
    }

    private void operationCommand(TOperation operation) {
        ctrl.executeOperation(operation);
        refreshView();
    }

    private void functionCommand(TFunction function) {
        ctrl.executeFunction(function);
        refreshView();
    }

    private void calculate() {
        ctrl.calculateExpression();
        refreshView();
    }

    private void resetAll() {
        ctrl.resetAll();
        refreshView();
    }

    private void memoryStore() {
        ctrl.executeMemoryCommand(TMemoryCommand.STORE);
        refreshView();
    }

    private void memoryLoad() {
        ctrl.executeMemoryCommand(TMemoryCommand.LOAD);
        refreshView();
    }

    private void memoryAdd() {
        ctrl.executeMemoryCommand(TMemoryCommand.ADD);
        refreshView();
    }

    private void memoryClear() {
        ctrl.executeMemoryCommand(TMemoryCommand.CLEAR);
        refreshView();
    }

    private void copyValue() {
        ctrl.executeClipboardCommand(TClipboardCommand.COPY);
        refreshView();
    }

    private void pasteValue() {
        ctrl.executeClipboardCommand(TClipboardCommand.PASTE);
        refreshView();
    }

    private void switchMode(NumberMode mode) {
        ctrl.switchMode(mode);
        refreshView();
        requestFocus();
    }

    private void refreshView() {
        displayField.setText(ctrl.getDisplay());
        modeLabel.setText("Режим: " + ctrl.getMode().getTitle() + " | Основание: " + ctrl.getBase());
        memoryLabel.setText("Memory: " + ctrl.getMemoryState() + ("On".equals(ctrl.getMemoryState()) ? " (M)" : ""));
        clipboardLabel.setText("Clipboard: " + ctrl.getClipboardValue());
        statusLabel.setText("Состояние: " + ctrl.getState() + " | Сообщение: " + ctrl.getStatusText());

        baseSelector.setValue(ctrl.getBase());
        updateDigitButtons();
        updateSeparatorButtons();
    }

    private void updateDigitButtons() {
        for (Map.Entry<Integer, Button> entry : digitButtons.entrySet()) {
            entry.getValue().setDisable(!ctrl.isDigitAllowed(entry.getKey()));
        }
    }

    private void updateSeparatorButtons() {
        primarySeparatorButton.setText(ctrl.getPrimarySeparatorLabel());
        primarySeparatorButton.setDisable(ctrl.getPrimarySeparatorLabel().isBlank());

        secondarySeparatorButton.setText(ctrl.getSecondarySeparatorLabel().isBlank() ? "—" : ctrl.getSecondarySeparatorLabel());
        secondarySeparatorButton.setDisable(ctrl.getSecondarySeparatorLabel().isBlank());

        Tooltip.install(primarySeparatorButton, new Tooltip("Основной разделитель режима"));
        Tooltip.install(secondarySeparatorButton, new Tooltip("Дополнительный разделитель режима"));
    }

    private void showHelpDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Справка");
        alert.setHeaderText("Как пользоваться");
        alert.setContentText(ctrl.getHelpText());
        alert.getDialogPane().setPrefSize(560, 240);
        alert.showAndWait();
        requestFocus();
    }

    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("Универсальный калькулятор");
        alert.setContentText("""
                Реализованы режимы:
                • p-ичные числа;
                • рациональные дроби;
                • комплексные числа.

                Доступны:
                • память MC/MR/MS/M+;
                • буфер обмена;
                • функции Sqr и Rev;
                • выбор основания системы счисления;
                • управление через кнопки и клавиатуру.
                """);
        alert.getDialogPane().setPrefSize(620, 320);
        alert.showAndWait();
        requestFocus();
    }

    private void setupKeyboardHandlers() {
        setOnKeyPressed(event -> {
            KeyCode code = event.getCode();

            if (event.isControlDown()) {
                switch (code) {
                    case C -> {
                        copyValue();
                        return;
                    }
                    case V -> {
                        pasteValue();
                        return;
                    }
                    default -> {
                    }
                }
            }

            switch (code) {
                case ESCAPE -> resetAll();
                case DELETE -> editorCommand(TAEditor.CMD_CLEAR);
                case BACK_SPACE -> editorCommand(TAEditor.CMD_BACKSPACE);
                case ENTER -> calculate();

                case DIGIT0, NUMPAD0 -> digitOrZero(0);
                case DIGIT1, NUMPAD1 -> digitOrZero(1);
                case DIGIT2, NUMPAD2 -> digitOrZero(2);
                case DIGIT3, NUMPAD3 -> digitOrZero(3);
                case DIGIT4, NUMPAD4 -> digitOrZero(4);
                case DIGIT5, NUMPAD5 -> digitOrZero(5);
                case DIGIT6, NUMPAD6 -> digitOrZero(6);
                case DIGIT7, NUMPAD7 -> digitOrZero(7);
                case DIGIT8, NUMPAD8 -> digitOrZero(8);
                case DIGIT9, NUMPAD9 -> digitOrZero(9);

                case A -> digitOrZero(10);
                case B -> digitOrZero(11);
                case C -> digitOrZero(12);
                case D -> digitOrZero(13);
                case E -> digitOrZero(14);
                case F -> digitOrZero(15);

                case COMMA, PERIOD, DECIMAL -> primarySeparatorCommand();

                case I -> {
                    if (!ctrl.getSecondarySeparatorLabel().isBlank()) {
                        secondarySeparatorCommand();
                    }
                }

                case PLUS, ADD -> operationCommand(TOperation.ADD);
                case MINUS, SUBTRACT -> operationCommand(TOperation.SUB);
                case MULTIPLY -> operationCommand(TOperation.MUL);
                case DIVIDE -> operationCommand(TOperation.DIV);

                case SLASH -> {
                    if (ctrl.getMode() == NumberMode.FRACTION) {
                        primarySeparatorCommand();
                    } else {
                        operationCommand(TOperation.DIV);
                    }
                }

                case EQUALS -> {
                    if (event.isShiftDown()) {
                        operationCommand(TOperation.ADD);
                    } else {
                        calculate();
                    }
                }

                default -> {
                }
            }
        });
    }

    private void digitOrZero(int digit) {
        if (!ctrl.isDigitAllowed(digit)) {
            return;
        }
        if (digit == 0) {
            editorCommand(TAEditor.CMD_ADD_ZERO);
        } else {
            digitCommand(digit);
        }
    }
}
