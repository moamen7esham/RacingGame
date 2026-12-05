package ui;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import model.Vehicle;

/**
 * JavaFX drawing of a vehicle. The Vehicle class itself has no JavaFX code;
 * this sprite just copies its position and heading every frame (rotation bonus).
 */
public class VehicleSprite extends Group {
    private final Translate translate = new Translate();
    private final Rotate rotate = new Rotate();
    private final Rectangle flame;

    public VehicleSprite(Vehicle v, Color color) {
        double len = v.getLength();
        double wid = v.getWidth();

        flame = new Rectangle(-len / 2 - 14, -wid / 4, 16, wid / 2);
        flame.setFill(Color.ORANGE);
        flame.setVisible(false);
        getChildren().add(flame);

        switch (v.getName()) {
            case "Truck" -> buildTruck(len, wid, color);
            case "Bike" -> buildBike(len, wid, color);
            default -> buildCar(len, wid, color);
        }
        getTransforms().addAll(translate, rotate);
    }

    private void buildCar(double len, double wid, Color color) {
        addWheels(len, wid);
        Rectangle body = new Rectangle(-len / 2, -wid / 2, len, wid);
        body.setArcWidth(10);
        body.setArcHeight(10);
        body.setFill(color);
        body.setStroke(Color.BLACK);
        Rectangle stripe = new Rectangle(-len / 2, -2, len, 4);
        stripe.setFill(Color.web("#ffffff", 0.45));
        Rectangle front = new Rectangle(len * 0.08, -wid / 2 + 3, len * 0.2, wid - 6);
        front.setFill(Color.web("#bde0fe"));
        Rectangle rear = new Rectangle(-len * 0.3, -wid / 2 + 3, len * 0.12, wid - 6);
        rear.setFill(Color.web("#8fb8de"));
        getChildren().addAll(body, stripe, front, rear);
    }

    private void buildTruck(double len, double wid, Color color) {
        addWheels(len, wid);
        Rectangle cargo = new Rectangle(-len / 2, -wid / 2, len * 0.64, wid);
        cargo.setFill(color.darker());
        cargo.setStroke(Color.BLACK);
        Rectangle cab = new Rectangle(-len / 2 + len * 0.66, -wid / 2 + 2, len * 0.34, wid - 4);
        cab.setArcWidth(8);
        cab.setArcHeight(8);
        cab.setFill(color);
        cab.setStroke(Color.BLACK);
        Rectangle glass = new Rectangle(len / 2 - len * 0.14, -wid / 2 + 5, len * 0.08, wid - 10);
        glass.setFill(Color.web("#bde0fe"));
        getChildren().addAll(cargo, cab, glass);
    }

    private void buildBike(double len, double wid, Color color) {
        Rectangle rear = new Rectangle(-len / 2, -2, 9, 4);
        Rectangle front = new Rectangle(len / 2 - 9, -2, 9, 4);
        rear.setFill(Color.BLACK);
        front.setFill(Color.BLACK);
        Rectangle body = new Rectangle(-len / 2 + 6, -wid / 2, len - 12, wid);
        body.setArcWidth(12);
        body.setArcHeight(12);
        body.setFill(color);
        body.setStroke(Color.BLACK);
        Circle helmet = new Circle(0, 0, wid / 2 - 1, Color.web("#222222"));
        getChildren().addAll(rear, front, body, helmet);
    }

    private void addWheels(double len, double wid) {
        for (double wx : new double[] {-len * 0.28, len * 0.28}) {
            for (double wy : new double[] {-wid / 2 - 2, wid / 2 - 2}) {
                Rectangle wheel = new Rectangle(wx - 5, wy, 10, 4);
                wheel.setFill(Color.BLACK);
                getChildren().add(wheel);
            }
        }
    }

    /** Copies position / heading from the model (call every frame). */
    public void sync(Vehicle v) {
        translate.setX(v.getX());
        translate.setY(v.getY());
        rotate.setAngle(Math.toDegrees(v.getHeading()));
        flame.setVisible(v.isBoosted());
        setOpacity(v.isLosingControl() ? 0.7 : 1.0);
    }
}
