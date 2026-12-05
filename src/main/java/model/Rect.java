package model;

/** Simple axis-aligned rectangle used by the game logic (no JavaFX dependency). */
public class Rect {
    private final double x, y, width, height;

    public Rect(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }

    public boolean intersects(Rect o) {
        return x < o.x + o.width && x + width > o.x
            && y < o.y + o.height && y + height > o.y;
    }

    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }
}
