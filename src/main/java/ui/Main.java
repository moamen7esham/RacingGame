package ui;

import javafx.application.Application;

/** Launcher class (avoids the "JavaFX runtime components are missing" error in IDEs). */
public class Main {
    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
