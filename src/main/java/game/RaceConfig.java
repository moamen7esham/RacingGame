package game;

/** Choices made on the selection screen. */
public class RaceConfig {
    private final String name1, vehicle1, name2, vehicle2;
    private final int laps;

    public RaceConfig(String name1, String vehicle1, String name2, String vehicle2, int laps) {
        this.name1 = name1;
        this.vehicle1 = vehicle1;
        this.name2 = name2;
        this.vehicle2 = vehicle2;
        this.laps = laps;
    }

    public String getName1() { return name1; }
    public String getVehicle1() { return vehicle1; }
    public String getName2() { return name2; }
    public String getVehicle2() { return vehicle2; }
    public int getLaps() { return laps; }
}
