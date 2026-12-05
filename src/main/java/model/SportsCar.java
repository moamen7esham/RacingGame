package model;

public class SportsCar extends Vehicle {
    public SportsCar() {
        super("Sports Car", 300, 220, 6, 40, 20);
    }

    @Override
    public void onCollision() {
        scaleSpeed(0.65);   // loses speed...
        loseControl(0.8);   // ...and loses more control than the others
    }

    @Override
    public String getSpecialEffect() {
        return "Loses control for a moment after hitting an obstacle";
    }
}
