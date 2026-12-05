package model;

/** Cone/barrel. Disappears after being hit (same rule for every obstacle). */
public class Obstacle extends TrackObject {
    public Obstacle(double x, double y) {
        super(x, y, 24, 24);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.onCollision();   // each vehicle reacts in its own way
        deactivate();
    }

    @Override
    public Kind getKind() { return Kind.OBSTACLE; }
}
