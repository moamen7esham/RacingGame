package game;

import model.Checkpoint;
import model.Player;
import model.Rect;
import model.Track;
import model.TrackObject;
import model.Vehicle;
import model.VehicleFactory;

/**
 * All race rules live here - no JavaFX. The UI only calls update() every frame
 * and reads the state to draw it.
 */
public class GameEngine {
    public enum State { COUNTDOWN, RACING, FINISHED }

    private static final double COUNTDOWN_SECONDS = 3.0;

    private final Track track = new Track();
    private final Player player1;
    private final Player player2;
    private final int targetLaps;

    private State state = State.COUNTDOWN;
    private double countdownRemaining = COUNTDOWN_SECONDS;
    private double raceTime = 0;
    private Player winner;

    public GameEngine(RaceConfig config) {
        this.targetLaps = config.getLaps();
        Vehicle v1 = VehicleFactory.create(config.getVehicle1());
        Vehicle v2 = VehicleFactory.create(config.getVehicle2());
        double[] s1 = track.getStartPosition(0);
        double[] s2 = track.getStartPosition(1);
        v1.resetForStart(s1[0], s1[1], s1[2]);
        v2.resetForStart(s2[0], s2[1], s2[2]);
        player1 = new Player(config.getName1(), v1);
        player2 = new Player(config.getName2(), v2);
    }

    public void update(double dt, ControlState c1, ControlState c2) {
        switch (state) {
            case COUNTDOWN -> {
                // players cannot move during the countdown
                countdownRemaining -= dt;
                if (countdownRemaining <= 0) {
                    state = State.RACING;
                    raceTime = 0;
                }
            }
            case RACING -> {
                raceTime += dt;
                step(player1, c1, dt);
                step(player2, c2, dt);
                decideWinner();
            }
            case FINISHED -> { }
        }
    }

    private void step(Player player, ControlState c, double dt) {
        Vehicle v = player.getVehicle();
        double prevX = v.getX(), prevY = v.getY();
        boolean onRoad = track.isOnRoad(prevX, prevY);
        v.update(dt, c.isAccelerate(), c.isBrake(), c.getSteer(), onRoad);
        resolveWalls(v, prevX, prevY);
        keepInsideScreen(v);

        Rect box = v.getBounds();

        // Polymorphism: the loop never checks the exact type of the object
        for (TrackObject obj : track.getObjects()) {
            if (obj.isActive() && obj.getBounds().intersects(box)) {
                obj.applyEffect(v);
            }
        }

        // checkpoints must be crossed in order, then the finish line
        int next = player.getCheckpointIndex();
        if (next < track.getCheckpoints().size()) {
            Checkpoint cp = track.getCheckpoints().get(next);
            if (cp.getBounds().intersects(box)) {
                player.advanceCheckpoint();
            }
        } else if (track.getFinishLine().intersects(box)) {
            player.completeLap();   // resets the checkpoint index -> no double counting
            if (player.getLaps() >= targetLaps) {
                player.markFinished(raceTime);
            }
        }
    }

    /**
     * The red areas (middle island + outside of the road) are solid walls.
     * If the move put the vehicle inside a wall, try sliding along it, otherwise stop it.
     */
    private void resolveWalls(Vehicle v, double prevX, double prevY) {
        if (track.isDrivable(v.getBounds())) return;
        double nx = v.getX(), ny = v.getY();

        v.setPosition(nx, prevY);                       // keep only the horizontal move
        if (track.isDrivable(v.getBounds())) { v.scrapeWall(); return; }

        v.setPosition(prevX, ny);                       // keep only the vertical move
        if (track.isDrivable(v.getBounds())) { v.scrapeWall(); return; }

        v.setPosition(prevX, prevY);                    // blocked completely
        v.hitWall();
    }

    private void keepInsideScreen(Vehicle v) {
        double half = Math.max(v.getLength(), v.getWidth()) / 2;
        double x = v.getX(), y = v.getY();
        double cx = Math.max(half, Math.min(Track.WIDTH - half, x));
        double cy = Math.max(half, Math.min(Track.HEIGHT - half, y));
        if (cx != x || cy != y) {
            v.setPosition(cx, cy);
            v.hitWall();
        }
    }

    private void decideWinner() {
        boolean f1 = player1.isFinished();
        boolean f2 = player2.isFinished();
        if (!f1 && !f2) return;
        if (f1 && f2) {
            winner = player1.getFinishTime() <= player2.getFinishTime() ? player1 : player2;
        } else {
            winner = f1 ? player1 : player2;
        }
        state = State.FINISHED;
    }

    /** Lap shown in the HUD (1-based, never above the total). */
    public int getCurrentLap(Player p) {
        return Math.min(p.getLaps() + 1, targetLaps);
    }

    public Track getTrack() { return track; }
    public Player getPlayer1() { return player1; }
    public Player getPlayer2() { return player2; }
    public int getTargetLaps() { return targetLaps; }
    public State getState() { return state; }
    public double getRaceTime() { return raceTime; }
    public double getCountdownRemaining() { return countdownRemaining; }
    public Player getWinner() { return winner; }
}
