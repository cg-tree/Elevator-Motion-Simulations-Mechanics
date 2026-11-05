package simulator;

import common.MotionCommand;

/**
 * the MotionCommand executed and the ElevatorState after executing the MotionCommand
 * */
public record SimulationState(ElevatorState elevatorState, MotionCommand motionCommand, boolean carCollided, int lowerSensorState, int upperSensorState) {

}
