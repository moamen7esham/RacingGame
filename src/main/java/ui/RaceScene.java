package ui;

import game.ControlState;
import game.GameEngine;
import game.RaceConfig;
import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.transform.Rotate;
import model.Checkpoint;
import model.Player;
import model.Rect;
import model.Track;
import model.TrackObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Scene 2: draws the track, vehicles and HUD, runs the AnimationTimer game loop
 * and shows the winner popup. All rules are inside GameEngine.
 */
public class RaceScene {
    private static final double HUD_HEIGHT = 84;
    private static final String P1_COLOR = "#e53935";
    private static final String P2_COLOR = "#1e88e5";

    private final GameEngine engine;
    private final Scene scene;
    private final Pane gamePane = new Pane();
    private final Set<KeyCode> keys = new HashSet<>();
    private final AnimationTimer timer;
    private long lastNanos = 0;
    private final List<Animation> animations = new ArrayList<>();

    private final VehicleSprite sprite1;
    private final VehicleSprite sprite2;
    private final Map<TrackObject, Node> objectNodes = new HashMap<>();
    private final List<Node> debugNodes = new ArrayList<>();
    private boolean debug = false;
    private boolean winnerShown = false;

    private final HudPanel hud1;
    private final HudPanel hud2;
    private final Label timerLabel = new Label("00:00.00");
    private final Label countdownLabel = new Label();
    private final VBox winnerBox = new VBox(14);
    private final Label winnerTitle = new Label();
    private final Label winnerInfo = new Label();

    public RaceScene(RaceConfig config, Runnable onRestart, Runnable onMenu) {
        engine = new GameEngine(config);

        buildTrack();
        sprite1 = new VehicleSprite(engine.getPlayer1().getVehicle(), Color.web(P1_COLOR));
        sprite2 = new VehicleSprite(engine.getPlayer2().getVehicle(), Color.web(P2_COLOR));
        gamePane.getChildren().addAll(sprite1, sprite2);
        gamePane.setPrefSize(Track.WIDTH, Track.HEIGHT);
        gamePane.setMinSize(Track.WIDTH, Track.HEIGHT);
        gamePane.setMaxSize(Track.WIDTH, Track.HEIGHT);
        Rectangle clip = new Rectangle(Track.WIDTH, Track.HEIGHT);
        gamePane.setClip(clip);

        // ----- HUD -----
        hud1 = new HudPanel(P1_COLOR, engine.getPlayer1());
        hud2 = new HudPanel(P2_COLOR, engine.getPlayer2());
        timerLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 30));
        timerLabel.setStyle("-fx-text-fill: white;");
        Region left = new Region();
        Region right = new Region();
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        HBox hud = new HBox(hud1, left, timerLabel, right, hud2);
        hud.setAlignment(Pos.CENTER);
        hud.setPadding(new Insets(0, 10, 0, 10));
        hud.setMinHeight(HUD_HEIGHT);
        hud.setPrefHeight(HUD_HEIGHT);
        hud.setMaxHeight(HUD_HEIGHT);
        hud.setStyle("-fx-background-color: #11141c;");

        // ----- overlays -----
        countdownLabel.setFont(Font.font("Arial", FontWeight.BOLD, 150));
        countdownLabel.setStyle("-fx-text-fill: white; -fx-effect: dropshadow(gaussian, black, 12, 0.6, 0, 0);");
        countdownLabel.setMouseTransparent(true);

        buildWinnerBox(onRestart, onMenu);

        StackPane root = new StackPane(new VBox(hud, gamePane), countdownLabel, winnerBox);
        StackPane.setAlignment(winnerBox, Pos.CENTER);
        scene = new Scene(root, Track.WIDTH, Track.HEIGHT + HUD_HEIGHT);
        setupInput();

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0) {
                    lastNanos = now;
                    return;
                }
                double dt = Math.min((now - lastNanos) / 1_000_000_000.0, 0.05);
                lastNanos = now;
                engine.update(dt, controlsFor(true), controlsFor(false));
                render();
            }
        };
        render();
    }

    public Scene getScene() { return scene; }
    public void start() { timer.start(); }
    public void stop() {
        timer.stop();
        animations.forEach(Animation::stop);
    }
    public void clearInput() { keys.clear(); }

    // ------------------------------------------------------------------ input

    private void setupInput() {
        // event filters so the arrow keys are never used for focus navigation
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            KeyCode code = e.getCode();
            keys.add(code);
            if (code == KeyCode.F1) {
                debug = !debug;
                debugNodes.forEach(n -> n.setVisible(debug));
            }
            if (isGameKey(code)) e.consume();
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
            keys.remove(e.getCode());
            if (isGameKey(e.getCode())) e.consume();
        });
    }

    private boolean isGameKey(KeyCode c) {
        return c == KeyCode.W || c == KeyCode.A || c == KeyCode.S || c == KeyCode.D
            || c == KeyCode.UP || c == KeyCode.DOWN || c == KeyCode.LEFT || c == KeyCode.RIGHT;
    }

    /** Both players are read from the same key set, so simultaneous keys all work. */
    private ControlState controlsFor(boolean firstPlayer) {
        if (firstPlayer) {
            return new ControlState(keys.contains(KeyCode.W), keys.contains(KeyCode.S),
                keys.contains(KeyCode.A), keys.contains(KeyCode.D));
        }
        return new ControlState(keys.contains(KeyCode.UP), keys.contains(KeyCode.DOWN),
            keys.contains(KeyCode.LEFT), keys.contains(KeyCode.RIGHT));
    }

    // ------------------------------------------------------------------ drawing

    private void buildTrack() {
        Track t = engine.getTrack();
        Color dangerRed = Color.web("#c62828");

        // red = danger: the outside of the road and the middle island are solid walls
        Rectangle grass = new Rectangle(Track.WIDTH, Track.HEIGHT, dangerRed);

        Rect o = t.getOuterRoad();
        Rectangle road = new Rectangle(o.getX(), o.getY(), o.getWidth(), o.getHeight());
        road.setFill(Color.web("#4b4f56"));
        road.setStroke(Color.WHITE);
        road.setStrokeWidth(5);

        Rect in = t.getInnerIsland();
        Rectangle island = new Rectangle(in.getX(), in.getY(), in.getWidth(), in.getHeight());
        island.setFill(dangerRed);
        island.setStroke(Color.web("#ffeb3b"));
        island.setStrokeWidth(6);
        island.getStrokeDashArray().addAll(22.0, 14.0);

        // dashed centre line of the road
        Rectangle lane = new Rectangle(
            (o.getX() + in.getX()) / 2, (o.getY() + in.getY()) / 2,
            (o.getX() + o.getWidth() + in.getX() + in.getWidth()) / 2 - (o.getX() + in.getX()) / 2,
            (o.getY() + o.getHeight() + in.getY() + in.getHeight()) / 2 - (o.getY() + in.getY()) / 2);
        lane.setFill(null);
        lane.setStroke(Color.web("#dddddd", 0.7));
        lane.setStrokeWidth(3);
        lane.getStrokeDashArray().addAll(20.0, 16.0);

        gamePane.getChildren().addAll(grass, road, island, lane);
        buildDangerSigns(in);

        // checkered start / finish line
        Rect f = t.getFinishLine();
        double rowH = 16;
        double colW = f.getWidth() / 2;
        int rows = (int) (f.getHeight() / rowH);
        Group finish = new Group();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < 2; c++) {
                Rectangle sq = new Rectangle(f.getX() + c * colW, f.getY() + r * rowH, colW, rowH);
                sq.setFill((r + c) % 2 == 0 ? Color.WHITE : Color.BLACK);
                finish.getChildren().add(sq);
            }
        }
        gamePane.getChildren().add(finish);

        // obstacles, boosts, oil spills
        for (TrackObject obj : t.getObjects()) {
            Node node = createObjectNode(obj);
            objectNodes.put(obj, node);
            gamePane.getChildren().add(node);
        }

        // checkpoints (hidden - press F1 to show them)
        for (Checkpoint cp : t.getCheckpoints()) {
            Rect b = cp.getBounds();
            Rectangle r = new Rectangle(b.getX(), b.getY(), b.getWidth(), b.getHeight());
            r.setFill(Color.web("#ffeb3b", 0.35));
            r.setStroke(Color.YELLOW);
            Text label = new Text(b.getX() + b.getWidth() / 2 - 5, b.getY() + b.getHeight() / 2 + 6,
                String.valueOf(cp.getIndex() + 1));
            label.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            Group g = new Group(r, label);
            g.setVisible(false);
            g.setMouseTransparent(true);
            debugNodes.add(g);
            gamePane.getChildren().add(g);
        }
    }

    /** Animated "DANGER - DO NOT ENTER" signs on the island and along the outer red border. */
    private void buildDangerSigns(Rect island) {
        // warning triangle with "!"
        Polygon triangle = new Polygon(0, -34, 38, 30, -38, 30);
        triangle.setFill(Color.web("#ffeb3b"));
        triangle.setStroke(Color.BLACK);
        triangle.setStrokeWidth(4);
        Text bang = new Text(-8, 22, "!");
        bang.setFont(Font.font("Arial", FontWeight.BOLD, 44));
        Group sign = new Group(triangle, bang);

        Label danger = dangerLabel("DANGER", 64);
        Label noEntry = dangerLabel("DO NOT ENTER", 30);

        VBox center = new VBox(6, sign, danger, noEntry);
        center.setAlignment(Pos.CENTER);
        center.setPrefSize(island.getWidth(), island.getHeight());
        center.setLayoutX(island.getX());
        center.setLayoutY(island.getY());
        center.setMouseTransparent(true);
        gamePane.getChildren().add(center);

        pulse(center, 1.07, 0.6);   // the whole sign gently "breathes"
        blink(noEntry, 0.25, 0.45); // the text blinks

        // red border strips: top, bottom, left (rotated), right (rotated)
        String text = "DANGER  -  DO NOT ENTER  -  DANGER  -  DO NOT ENTER";
        double w = Track.WIDTH, h = Track.HEIGHT;
        gamePane.getChildren().addAll(
            stripSign(text, w, 0, 9, 0),
            stripSign(text, w, 0, h - 31, 0),
            stripSign(text, h, 20 - h / 2, h / 2 - 11, -90),
            stripSign(text, h, w - 20 - h / 2, h / 2 - 11, 90));
    }

    private Node stripSign(String text, double length, double x, double y, double rotation) {
        Label l = dangerLabel(text, 17);
        HBox box = new HBox(l);
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(length, 22);
        box.setMinSize(length, 22);
        box.setMaxSize(length, 22);
        box.setLayoutX(x);
        box.setLayoutY(y);
        box.setRotate(rotation);
        box.setMouseTransparent(true);
        blink(box, 0.35, 0.5);
        return box;
    }

    private Label dangerLabel(String text, double size) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", FontWeight.BOLD, size));
        l.setStyle("-fx-text-fill: white; -fx-effect: dropshadow(gaussian, black, 6, 0.7, 0, 0);");
        l.setMouseTransparent(true);
        return l;
    }

    private void blink(Node node, double minOpacity, double seconds) {
        FadeTransition ft = new FadeTransition(Duration.seconds(seconds), node);
        ft.setFromValue(1.0);
        ft.setToValue(minOpacity);
        ft.setAutoReverse(true);
        ft.setCycleCount(Animation.INDEFINITE);
        ft.play();
        animations.add(ft);
    }

    private void pulse(Node node, double scale, double seconds) {
        ScaleTransition st = new ScaleTransition(Duration.seconds(seconds), node);
        st.setToX(scale);
        st.setToY(scale);
        st.setAutoReverse(true);
        st.setCycleCount(Animation.INDEFINITE);
        st.play();
        animations.add(st);
    }

    private Node createObjectNode(TrackObject obj) {
        Group g = new Group();
        switch (obj.getKind()) {
            case OBSTACLE -> {
                Polygon cone = new Polygon(-12, 12, 12, 12, 0, -14);
                cone.setFill(Color.web("#ff6f00"));
                cone.setStroke(Color.BLACK);
                Rectangle stripe = new Rectangle(-7, 1, 14, 4);
                stripe.setFill(Color.WHITE);
                g.getChildren().addAll(cone, stripe);
            }
            case BOOST -> {
                double length = Math.max(obj.getWidth(), obj.getHeight());
                double width = Math.min(obj.getWidth(), obj.getHeight());
                Rectangle pad = new Rectangle(-length / 2, -width / 2, length, width);
                pad.setArcWidth(8);
                pad.setArcHeight(8);
                pad.setFill(Color.web("#ffd600"));
                pad.setStroke(Color.web("#ff6f00"));
                pad.setStrokeWidth(2);
                g.getChildren().add(pad);
                // three chevrons pointing right; the whole pad is then rotated to the lap direction
                for (double dx : new double[] {-18, 0, 18}) {
                    Polygon chevron = new Polygon(dx - 7, -9, dx - 1, -9, dx + 7, 0,
                                                  dx - 1, 9, dx - 7, 9, dx + 1, 0);
                    chevron.setFill(Color.web("#bf360c"));
                    g.getChildren().add(chevron);
                }
                g.getTransforms().add(new Rotate(obj.getHeadingDegrees()));
            }
            case OIL_SPILL -> {
                Ellipse oil = new Ellipse(obj.getWidth() / 2, obj.getHeight() / 2);
                oil.setFill(Color.web("#0b0b10", 0.9));
                Ellipse shine = new Ellipse(-8, -6, 10, 5);
                shine.setFill(Color.web("#7e57c2", 0.55));
                g.getChildren().addAll(oil, shine);
            }
        }
        g.setTranslateX(obj.getX());
        g.setTranslateY(obj.getY());
        g.setMouseTransparent(true);
        return g;
    }

    private void buildWinnerBox(Runnable onRestart, Runnable onMenu) {
        winnerTitle.setFont(Font.font("Arial", FontWeight.BOLD, 38));
        winnerTitle.setStyle("-fx-text-fill: #ffd54f;");
        winnerInfo.setFont(Font.font("Arial", 20));
        winnerInfo.setStyle("-fx-text-fill: white;");
        winnerInfo.setAlignment(Pos.CENTER);

        Button restart = new Button("Restart");
        Button menu = new Button("Back to Menu");
        String btnStyle = "-fx-font-size: 18px; -fx-padding: 8 28 8 28; -fx-font-weight: bold;";
        restart.setStyle(btnStyle + "-fx-background-color: #43a047; -fx-text-fill: white;");
        menu.setStyle(btnStyle + "-fx-background-color: #546e7a; -fx-text-fill: white;");
        restart.setOnAction(e -> onRestart.run());
        menu.setOnAction(e -> onMenu.run());
        HBox buttons = new HBox(18, restart, menu);
        buttons.setAlignment(Pos.CENTER);

        winnerBox.getChildren().addAll(winnerTitle, winnerInfo, buttons);
        winnerBox.setAlignment(Pos.CENTER);
        winnerBox.setPadding(new Insets(28));
        winnerBox.setMaxSize(560, 280);
        winnerBox.setStyle("-fx-background-color: rgba(15,18,28,0.93); -fx-background-radius: 14; "
            + "-fx-border-color: #ffd54f; -fx-border-width: 3; -fx-border-radius: 14;");
        winnerBox.setVisible(false);
    }

    // ------------------------------------------------------------------ per frame

    private void render() {
        sprite1.sync(engine.getPlayer1().getVehicle());
        sprite2.sync(engine.getPlayer2().getVehicle());
        objectNodes.forEach((obj, node) -> node.setVisible(obj.isActive()));

        hud1.update(engine, engine.getPlayer1());
        hud2.update(engine, engine.getPlayer2());
        timerLabel.setText(formatTime(engine.getRaceTime()));

        // 3 - 2 - 1 - GO!
        switch (engine.getState()) {
            case COUNTDOWN -> {
                countdownLabel.setText(String.valueOf((int) Math.ceil(engine.getCountdownRemaining())));
                countdownLabel.setVisible(true);
            }
            case RACING -> {
                boolean showGo = engine.getRaceTime() < 0.8;
                countdownLabel.setText("GO!");
                countdownLabel.setStyle("-fx-text-fill: #69f0ae; "
                    + "-fx-effect: dropshadow(gaussian, black, 12, 0.6, 0, 0);");
                countdownLabel.setVisible(showGo);
            }
            case FINISHED -> countdownLabel.setVisible(false);
        }

        if (engine.getState() == GameEngine.State.FINISHED && !winnerShown) {
            winnerShown = true;
            Player w = engine.getWinner();
            winnerTitle.setText("WINNER: " + w.getName());
            winnerInfo.setText("Vehicle: " + w.getVehicle().getName()
                + "\nTotal race time: " + formatTime(w.getFinishTime()));
            winnerBox.setVisible(true);
            timer.stop();
        }
    }

    private static String formatTime(double seconds) {
        int minutes = (int) (seconds / 60);
        double secs = seconds - minutes * 60;
        return String.format(Locale.US, "%02d:%05.2f", minutes, secs);
    }

    // ------------------------------------------------------------------ HUD panel

    /** Lap, vehicle name and speed for one player. */
    private static class HudPanel extends VBox {
        private final Label lap = new Label();
        private final Label speed = new Label();
        private final ProgressBar bar = new ProgressBar(0);

        HudPanel(String hexColor, Player player) {
            super(3);
            setPadding(new Insets(6, 14, 6, 12));
            setPrefWidth(320);
            setStyle("-fx-background-color: #1b1f2a; -fx-border-color: " + hexColor
                + "; -fx-border-width: 0 0 0 6;");

            Label header = new Label(player.getName() + "  -  " + player.getVehicle().getName());
            header.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
            lap.setStyle("-fx-text-fill: #ffd54f; -fx-font-size: 15px; -fx-font-weight: bold;");
            speed.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
            speed.setPrefWidth(95);
            bar.setPrefWidth(180);
            HBox speedRow = new HBox(8, speed, bar);
            speedRow.setAlignment(Pos.CENTER_LEFT);
            getChildren().addAll(header, lap, speedRow);
        }

        void update(GameEngine engine, Player p) {
            lap.setText("Lap " + engine.getCurrentLap(p) + "/" + engine.getTargetLaps());
            double kmh = Math.abs(p.getVehicle().getSpeed()) * 0.4;
            speed.setText((int) kmh + " km/h");
            bar.setProgress(Math.min(1.0, Math.abs(p.getVehicle().getSpeed())
                / (p.getVehicle().getMaxSpeed() * 1.5)));
        }
    }
}
