package common;

public class BuildingConfigFactory {
    public static BuildingConfig getBuildingConfig(double floorToFloorHeight,
                                                   double floorThickness,
                                                   double sensorTolerance) {
        return new BuildingConfig(floorToFloorHeight, floorToFloorHeight,
                floorThickness, 0, floorToFloorHeight - floorThickness,
                floorToFloorHeight, sensorTolerance / 2, sensorTolerance);
    }

    public static BuildingConfig getBuildingConfig() {
        return getBuildingConfig(10, 5, 0.01);
    }
}
