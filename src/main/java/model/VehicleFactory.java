package model;

import java.util.List;

/** Creates vehicles by name so the UI never needs to know the concrete classes. */
public final class VehicleFactory {
    public static final List<String> TYPES = List.of("Sports Car", "Truck", "Bike");

    private VehicleFactory() { }

    public static Vehicle create(String type) {
        return switch (type) {
            case "Sports Car" -> new SportsCar();
            case "Truck" -> new Truck();
            case "Bike" -> new Bike();
            default -> throw new IllegalArgumentException("Unknown vehicle: " + type);
        };
    }
}
