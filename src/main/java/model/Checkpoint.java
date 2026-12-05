package model;

/** Invisible rectangle (can be shown in debug mode) that must be crossed in order. */
public class Checkpoint {
    private final int index;
    private final Rect bounds;

    public Checkpoint(int index, Rect bounds) {
        this.index = index;
        this.bounds = bounds;
    }

    public int getIndex() { return index; }
    public Rect getBounds() { return bounds; }
}
