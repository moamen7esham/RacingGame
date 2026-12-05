package model;

/**
 * Speed pad: temporary speed increase (2 seconds). Stays on the track.
 * The arrows point in the driving direction of the lap (heading in degrees:
 * 0 = right, 90 = down, 180 = left, 270 = up).
 */
public class Boost extends TrackObject {
    public static final double DURATION = 2.0;
    private static final double LENGTH = 60;   // along the driving direction
    private static final double WIDTH = 30;

    private final double headingDegrees;

    public Boost(double x, double y, double headingDegrees) {
        super(x, y, isVertical(headingDegrees) ? WIDTH : LENGTH,
                    isVertical(headingDegrees) ? LENGTH : WIDTH);
        this.headingDegrees = headingDegrees;
    }

    private static boolean isVertical(double degrees) {
        double d = ((degrees % 180) + 180) % 180;
        return d == 90;
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.applyBoost(DURATION);
    }

    @Override
    public Kind getKind() { return Kind.BOOST; }

    @Override
    public double getHeadingDegrees() { return headingDegrees; }
}
