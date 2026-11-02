package simulator;

import common.MotionCommand;
import common.SensorPlacement;

public interface SimulatorApi {
    void step(double dt, MotionCommand command);//(seconds, command)->nextState
    double getSensorPos(int floorNumber, SensorPlacement placement);//(floor#,placement)-> height in meters
    double getElevatorSensorPos(double elevatorPos, SensorPlacement placement);//(meters,placement)-> height in meters
    boolean getSensorValue(double pos1, double pos2, double tol);// (meters,meters,meters)-> boolean
    SimulationState getSimulationState();
}
