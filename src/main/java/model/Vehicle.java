package model;

/**
 * Abstract base class for every vehicle (Abstraction).
 * Contains NO JavaFX code - only game logic. All fields are private (Encapsulation).
 *
 * Units: positions in pixels, speed in px/s, heading in radians
 * (0 = facing right, positive = clockwise on screen because y points down).
 */
public abstract class Vehicle {
    private static final double BRAKE_FACTOR = 2.5;        // braking = acceleration * factor
    private static final double FRICTION = 120;            // natural slow down (px/s^2)
    private static final double OVERSPEED_DRAG = 500;      // how fast we fall back to the speed cap
    private static final double BOOST_SPEED_MULT = 1.5;
    private static final double BOOST_ACCEL_MULT = 2.5;
    private static final double OFFROAD_SPEED_MULT = 0.35; // grass slows the vehicle down
    private static final double REVERSE_FRACTION = 0.3;    // max reverse speed = 30% of max speed
    private static final double MIN_STEER_SPEED = 80;      // below this speed turning is reduced
    private static final double TURN_RATE_PER_HANDLING = 0.45; // rad/s for every handling point

    private final String name;
    private final double maxSpeed;      // px/s
    private final double acceleration;  // px/s^2
    private final double handling;      // 1..10 (higher = turns faster)
    private final double length;        // used for drawing and collision box
    private final double width;

    private double x, y;
    private double speed;
    private double heading;
    private double boostTimer;          // seconds left of boost
    private double steerLockTimer;      // seconds left without steering control
    private boolean offRoad;

    protected Vehicle(String name, double maxSpeed, double acceleration,
                      double handling, double length, double width) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.length = length;
        this.width = width;
    }

    // ---------- abstract behaviour (each vehicle type reacts differently) ----------

    /** Called when the vehicle hits an obstacle. Each subclass decides the reaction. */
    public abstract void onCollision();

    /** Short description of the vehicle's special behaviour (shown in the menu). */
    public abstract String getSpecialEffect();

    // ---------- helpers for subclasses ----------

    protected void scaleSpeed(double factor) {
        setSpeed(speed * factor);
    }

    protected void loseControl(double seconds) {
        steerLockTimer = Math.max(steerLockTimer, seconds);
    }

    // ---------- effects applied by track objects ----------

    public void applyBoost(double seconds) {
        if (!isBoosted()) {
            setSpeed(speed + 0.25 * maxSpeed); // small kick when the boost starts
        }
        boostTimer = Math.max(boostTimer, seconds);
    }

    public void applyOilSlip(double seconds) {
        loseControl(seconds);
    }

    /** Head-on wall hit: loses most of its speed. */
    public void hitWall() {
        setSpeed(speed * 0.4);
    }

    /** Sliding along a wall: loses a little speed. */
    public void scrapeWall() {
        setSpeed(speed * 0.96);
    }

    // ---------- movement ----------

    /**
     * Advances the vehicle by dt seconds.
     * @param steer -1 = left, 0 = straight, +1 = right
     */
    public void update(double dt, boolean accelerate, boolean brake, int steer, boolean onRoad) {
        this.offRoad = !onRoad;
        if (boostTimer > 0) boostTimer = Math.max(0, boostTimer - dt);
        if (steerLockTimer > 0) steerLockTimer = Math.max(0, steerLockTimer - dt);

        double cap = getCurrentMaxSpeed();
        double acc = acceleration * (isBoosted() ? BOOST_ACCEL_MULT : 1.0);

        // gradual acceleration (never jumps to max speed)
        if (accelerate && !brake) {
            speed += (speed < 0 ? BRAKE_FACTOR * acceleration : acc) * dt;
        } else if (brake && !accelerate) {
            speed -= BRAKE_FACTOR * acceleration * dt; // brakes first, then reverses
        } else {
            double f = FRICTION * dt;
            if (speed > 0) speed = Math.max(0, speed - f);
            else speed = Math.min(0, speed + f);
        }

        if (speed > cap) speed = Math.max(cap, speed - OVERSPEED_DRAG * dt);
        double reverseCap = -REVERSE_FRACTION * maxSpeed * (offRoad ? 0.5 : 1.0);
        if (speed < reverseCap) speed = reverseCap;

        // steering: only possible while moving and not on oil / after a crash
        if (steer != 0 && steerLockTimer <= 0) {
            double speedFactor = Math.min(1.0, Math.abs(speed) / MIN_STEER_SPEED);
            if (accelerate || brake) speedFactor = Math.max(speedFactor, 0.35); // lets you turn away from a wall
            double direction = speed >= 0 ? 1 : -1;
            double turnRate = handling * TURN_RATE_PER_HANDLING; // handling affects turning
            heading += steer * turnRate * speedFactor * direction * dt;
        }

        // the vehicle always moves in the direction it is facing
        x += Math.cos(heading) * speed * dt;
        y += Math.sin(heading) * speed * dt;
    }

    public double getCurrentMaxSpeed() {
        double cap = maxSpeed;
        if (isBoosted()) cap *= BOOST_SPEED_MULT;
        if (offRoad) cap *= OFFROAD_SPEED_MULT;
        return cap;
    }

    public void resetForStart(double x, double y, double heading) {
        this.x = x;
        this.y = y;
        this.heading = heading;
        this.speed = 0;
        this.boostTimer = 0;
        this.steerLockTimer = 0;
        this.offRoad = false;
    }

    /** Collision box (kept square so it does not depend on the rotation). */
    public Rect getBounds() {
        double side = 0.8 * (length + width) / 2.0;
        return new Rect(x - side / 2, y - side / 2, side, side);
    }

    // ---------- getters / controlled setters ----------

    public String getName() { return name; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public double getLength() { return length; }
    public double getWidth() { return width; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getSpeed() { return speed; }
    public double getHeading() { return heading; }
    public boolean isBoosted() { return boostTimer > 0; }
    public boolean isLosingControl() { return steerLockTimer > 0; }
    public boolean isOffRoad() { return offRoad; }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void setHeading(double heading) { this.heading = heading; }

    public void setSpeed(double speed) {
        double limit = maxSpeed * BOOST_SPEED_MULT * 1.1;
        this.speed = Math.max(-limit, Math.min(limit, speed));
    }
}
