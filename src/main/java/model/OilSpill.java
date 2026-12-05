package model;

/** Bonus: the vehicle loses steering control for 1 second and keeps sliding straight. */
public class OilSpill extends TrackObject {
    public static final double SLIP_SECONDS = 1.0;

    public OilSpill(double x, double y) {
        super(x, y, 50, 40);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.applyOilSlip(SLIP_SECONDS);
    }

    @Override
    public Kind getKind() { return Kind.OIL_SPILL; }
}
