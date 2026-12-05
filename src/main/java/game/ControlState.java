package game;

/** What one player is pressing right now (built by the UI from the keyboard state). */
public class ControlState {
    private final boolean accelerate, brake, left, right;

    public ControlState(boolean accelerate, boolean brake, boolean left, boolean right) {
        this.accelerate = accelerate;
        this.brake = brake;
        this.left = left;
        this.right = right;
    }

    public static ControlState none() {
        return new ControlState(false, false, false, false);
    }

    public boolean isAccelerate() { return accelerate; }
    public boolean isBrake() { return brake; }

    /** -1 = left, 0 = straight, +1 = right (both keys cancel out). */
    public int getSteer() {
        return (right ? 1 : 0) - (left ? 1 : 0);
    }
}
