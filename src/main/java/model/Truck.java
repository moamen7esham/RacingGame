package model;

public class Truck extends Vehicle {
    public Truck() {
        super("Truck", 200, 100, 4, 50, 26);
    }

    @Override
    public void onCollision() {
        scaleSpeed(0.92);   // heavy: obstacles barely slow it down
    }

    @Override
    public String getSpecialEffect() {
        return "Obstacles slow it down much less";
    }
}
