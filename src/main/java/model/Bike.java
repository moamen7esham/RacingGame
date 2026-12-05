package model;

public class Bike extends Vehicle {
    public Bike() {
        super("Bike", 250, 160, 9, 30, 12);
    }

    @Override
    public void onCollision() {
        scaleSpeed(0.40);   // light: hitting an obstacle costs a lot of speed
    }

    @Override
    public String getSpecialEffect() {
        return "Hitting an obstacle costs more speed";
    }
}
