package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds the whole track layout: road, checkpoints, finish line, obstacles, boosts, oil.
 * The layout lives here (not inside the vehicle classes).
 *
 * The circuit is a rectangular ring driven COUNTER-CLOCKWISE:
 * start line (bottom) -> right side -> top -> left side -> back to the start line.
 */
public class Track {
    public static final double WIDTH = 1000;
    public static final double HEIGHT = 700;

    private final Rect outerRoad = new Rect(40, 40, 920, 620);
    private final Rect innerIsland = new Rect(240, 200, 520, 300);   // grass in the middle
    private final Rect finishLine = new Rect(492, 500, 16, 160);

    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> objects = new ArrayList<>();
    private final double[][] startPositions = {
        {450, 550, 0},   // player 1: x, y, heading
        {420, 615, 0}    // player 2
    };

    public Track() {
        // 5 checkpoints, in the order the cars drive through them
        checkpoints.add(new Checkpoint(0, new Rect(760, 340, 200, 20)));  // right side
        checkpoints.add(new Checkpoint(1, new Rect(690, 40, 20, 160)));   // top right
        checkpoints.add(new Checkpoint(2, new Rect(290, 40, 20, 160)));   // top left
        checkpoints.add(new Checkpoint(3, new Rect(40, 340, 200, 20)));   // left side
        checkpoints.add(new Checkpoint(4, new Rect(290, 500, 20, 160)));  // bottom left

        // obstacles (cones)
        double[][] cones = {
            {860, 280}, {840, 120}, {600, 140}, {400, 70}, {90, 250},
            {190, 420}, {230, 590}, {620, 560}, {780, 620}
        };
        for (double[] c : cones) objects.add(new Obstacle(c[0], c[1]));

        // boost pads
        // x, y, direction of the lap at that spot (0 = right, 90 = down, 180 = left, 270 = up)
        double[][] boosts = {
            {500, 100, 180},   // top straight: driving left
            {860, 400, 270},   // right side: driving up
            {140, 230, 90},    // left side: driving down
            {350, 600, 0}      // bottom straight: driving right
        };
        for (double[] b : boosts) objects.add(new Boost(b[0], b[1], b[2]));

        // oil spills (bonus)
        double[][] oils = { {900, 230}, {450, 150}, {110, 450}, {690, 516} };
        for (double[] o : oils) objects.add(new OilSpill(o[0], o[1]));
    }

    /** True if the point is on the asphalt (not on the outside grass or the middle island). */
    public boolean isOnRoad(double x, double y) {
        return outerRoad.contains(x, y) && !innerIsland.contains(x, y);
    }

    /**
     * True if the whole vehicle box is on the asphalt. The middle island and the
     * area outside the road are solid walls: a vehicle can never be inside them.
     */
    public boolean isDrivable(Rect box) {
        boolean insideOuter = box.getX() >= outerRoad.getX()
            && box.getY() >= outerRoad.getY()
            && box.getX() + box.getWidth() <= outerRoad.getX() + outerRoad.getWidth()
            && box.getY() + box.getHeight() <= outerRoad.getY() + outerRoad.getHeight();
        return insideOuter && !innerIsland.intersects(box);
    }

    public Rect getOuterRoad() { return outerRoad; }
    public Rect getInnerIsland() { return innerIsland; }
    public Rect getFinishLine() { return finishLine; }
    public List<Checkpoint> getCheckpoints() { return Collections.unmodifiableList(checkpoints); }
    public List<TrackObject> getObjects() { return Collections.unmodifiableList(objects); }

    /** @return {x, y, heading} for player slot 0 or 1 */
    public double[] getStartPosition(int slot) { return startPositions[slot].clone(); }
}
