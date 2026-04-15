package calculator.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CalculatorApp extends Application {
    @Override
    public void start(Stage stage) {
        CalculatorPane root = new CalculatorPane();
        Scene scene = new Scene(root, 560, 700);

        stage.setTitle("Универсальный калькулятор");
        stage.setScene(scene);
        stage.setMinWidth(560);
        stage.setMinHeight(700);
        stage.show();

        root.requestFocusForKeyboard();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
