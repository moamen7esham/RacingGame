package ui;

import game.RaceConfig;
import javafx.application.Application;
import javafx.stage.Stage;

/** Switches between the vehicle selection scene and the race scene. */
public class MainApp extends Application {
    private Stage stage;
    private RaceScene currentRace;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setTitle("Top-Down Racing Game");
        stage.setResizable(false);
        // avoid "stuck" keys when the window loses focus
        stage.focusedProperty().addListener((obs, was, is) -> {
            if (!is && currentRace != null) currentRace.clearInput();
        });
        showMenu();
        stage.show();
    }

    private void showMenu() {
        stopRace();
        stage.setScene(new SelectionScene(this::startRace).getScene());
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private void startRace(RaceConfig config) {
        stopRace();
        currentRace = new RaceScene(config, () -> startRace(config), this::showMenu);
        stage.setScene(currentRace.getScene());
        stage.sizeToScene();
        stage.centerOnScreen();
        currentRace.start();
    }

    private void stopRace() {
        if (currentRace != null) {
            currentRace.stop();
            currentRace = null;
        }
    }
}
