package ui;

import game.RaceConfig;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Vehicle;
import model.VehicleFactory;

import java.util.function.Consumer;

/** Scene 1: each player picks a vehicle, choose laps, press Start Race. */
public class SelectionScene {
    private final Scene scene;

    public SelectionScene(Consumer<RaceConfig> onStart) {
        Label title = new Label("TOP-DOWN RACING");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 40));
        title.setStyle("-fx-text-fill: white;");

        PlayerCard card1 = new PlayerCard("Player 1", "#e53935", "W / A / S / D", 0);
        PlayerCard card2 = new PlayerCard("Player 2", "#1e88e5", "Arrow keys", 1);
        HBox cards = new HBox(30, card1, card2);
        cards.setAlignment(Pos.CENTER);

        Label lapsLabel = new Label("Number of laps:");
        lapsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");
        ComboBox<Integer> lapsBox = new ComboBox<>(FXCollections.observableArrayList(1, 3, 5));
        lapsBox.setValue(3);
        HBox lapsRow = new HBox(12, lapsLabel, lapsBox);
        lapsRow.setAlignment(Pos.CENTER);

        Button start = new Button("START RACE");
        start.setStyle("-fx-background-color: #43a047; -fx-text-fill: white; "
            + "-fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 10 40 10 40;");
        start.setOnAction(e -> onStart.accept(new RaceConfig(
            card1.getPlayerName(), card1.getVehicleType(),
            card2.getPlayerName(), card2.getVehicleType(),
            lapsBox.getValue())));

        Label help = new Label("Accelerate / Brake / Steer:  P1 = W S A D   |   P2 = Arrow keys"
            + "   |   F1 = show checkpoints (debug)");
        help.setStyle("-fx-text-fill: #9aa4b5; -fx-font-size: 13px;");

        VBox root = new VBox(22, title, cards, lapsRow, start, help);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #1b1f2a;");
        scene = new Scene(root, 1000, 784);   // same size as the race scene (no window resize)
    }

    public Scene getScene() { return scene; }

    // ---------------------------------------------------------------------

    /** One player's panel: name, vehicle dropdown, preview and stats. */
    private static class PlayerCard extends VBox {
        private final TextField nameField;
        private final ComboBox<String> vehicleBox;
        private final Pane preview = new Pane();
        private final StatRow speedRow = new StatRow("Top speed");
        private final StatRow accelRow = new StatRow("Acceleration");
        private final StatRow handlingRow = new StatRow("Handling");
        private final Label special = new Label();
        private final Color color;

        PlayerCard(String defaultName, String hexColor, String controls, int defaultIndex) {
            super(10);
            this.color = Color.web(hexColor);
            setAlignment(Pos.TOP_CENTER);
            setPadding(new Insets(16));
            setPrefWidth(400);
            setStyle("-fx-background-color: #262b3a; -fx-background-radius: 10; "
                + "-fx-border-color: " + hexColor + "; -fx-border-width: 3; -fx-border-radius: 10;");

            Label header = new Label(defaultName + "  (" + controls + ")");
            header.setStyle("-fx-text-fill: " + hexColor + "; -fx-font-size: 18px; -fx-font-weight: bold;");

            nameField = new TextField(defaultName);
            nameField.setMaxWidth(220);

            vehicleBox = new ComboBox<>(FXCollections.observableArrayList(VehicleFactory.TYPES));
            vehicleBox.getSelectionModel().select(defaultIndex);

            preview.setPrefSize(160, 70);
            preview.setMinSize(160, 70);
            preview.setMaxSize(160, 70);

            special.setWrapText(true);
            special.setStyle("-fx-text-fill: #cfd6e4; -fx-font-size: 13px; -fx-font-style: italic;");

            getChildren().addAll(header, nameField, vehicleBox, preview,
                speedRow, accelRow, handlingRow, special);

            vehicleBox.valueProperty().addListener((o, a, b) -> refresh());
            refresh();
        }

        private void refresh() {
            Vehicle v = VehicleFactory.create(vehicleBox.getValue());
            speedRow.set(v.getMaxSpeed() / 350.0, String.valueOf((int) v.getMaxSpeed()));
            accelRow.set(v.getAcceleration() / 250.0, String.valueOf((int) v.getAcceleration()));
            handlingRow.set(v.getHandling() / 10.0, (int) v.getHandling() + " / 10");
            special.setText("Special: " + v.getSpecialEffect());

            VehicleSprite sprite = new VehicleSprite(v, color);
            sprite.setLayoutX(80);
            sprite.setLayoutY(35);
            sprite.setScaleX(1.6);
            sprite.setScaleY(1.6);
            preview.getChildren().setAll(sprite);
        }

        String getPlayerName() {
            String n = nameField.getText() == null ? "" : nameField.getText().trim();
            return n.isEmpty() ? "Player" : n;
        }

        String getVehicleType() { return vehicleBox.getValue(); }
    }

    /** "Label [=====   ] value" row. */
    private static class StatRow extends HBox {
        private final ProgressBar bar = new ProgressBar(0);
        private final Label value = new Label();

        StatRow(String text) {
            super(10);
            setAlignment(Pos.CENTER_LEFT);
            Label label = new Label(text);
            label.setPrefWidth(100);
            label.setStyle("-fx-text-fill: white;");
            value.setStyle("-fx-text-fill: white;");
            bar.setPrefWidth(190);
            getChildren().addAll(label, bar, value);
        }

        void set(double progress, String text) {
            bar.setProgress(Math.max(0, Math.min(1, progress)));
            value.setText(text);
        }
    }
}
