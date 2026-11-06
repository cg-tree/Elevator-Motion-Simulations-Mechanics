package simulator;

import common.MotionCommand;

/**
 * the MotionCommand executed and the ElevatorState after executing the MotionCommand
 * */
public record SimulationState(ElevatorState elevatorState,
                              MotionCommand motionCommand,
                              boolean carCollided,// condition
                              int upperSensor,//event
                              int lowerSensor,//event
                              boolean aligned,//event
                              boolean stopped) {//event

}
