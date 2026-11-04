package common;

public record CarDetection(SensorPlacement sensor, int floorNumber) implements BusPayload {}
