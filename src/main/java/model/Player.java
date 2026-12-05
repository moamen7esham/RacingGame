package model;

/** A player: owns a vehicle and tracks lap / checkpoint progress (Encapsulation). */
public class Player {
    private final String name;
    private final Vehicle vehicle;
    private int laps;
    private int checkpointIndex;
    private boolean finished;
    private double finishTime = -1;

    public Player(String name, Vehicle vehicle) {
        this.name = name;
        this.vehicle = vehicle;
    }

    public String getName() { return name; }
    public Vehicle getVehicle() { return vehicle; }
    public int getLaps() { return laps; }
    public int getCheckpointIndex() { return checkpointIndex; }
    public boolean isFinished() { return finished; }
    public double getFinishTime() { return finishTime; }

    /** Called when the player crosses the NEXT checkpoint in order. */
    public void advanceCheckpoint() { checkpointIndex++; }

    /** Called when all checkpoints were passed and the finish line is crossed. */
    public void completeLap() {
        laps++;
        checkpointIndex = 0;
    }

    public void markFinished(double time) {
        finished = true;
        finishTime = time;
    }
}
