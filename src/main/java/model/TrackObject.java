package model;

/**
 * Base class for everything placed on the track (Polymorphism).
 * The game loop calls applyEffect() on whatever object a vehicle touches,
 * without checking its exact type.
 */
public abstract class TrackObject {
    public enum Kind { OBSTACLE, BOOST, OIL_SPILL }

    private final double x, y;          // centre
    private final double width, height;
    private boolean active = true;

    protected TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public abstract void applyEffect(Vehicle v);

    /** Only used by the UI to choose how to draw the object. */
    public abstract Kind getKind();

    public Rect getBounds() {
        return new Rect(x - width / 2, y - height / 2, width, height);
    }

    /** Direction the object points in, in degrees (0 = right, 90 = down). Most objects ignore it. */
    public double getHeadingDegrees() { return 0; }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public boolean isActive() { return active; }

    protected void deactivate() { active = false; }
}
