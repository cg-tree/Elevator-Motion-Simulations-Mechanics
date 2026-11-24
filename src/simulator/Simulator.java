package simulator;

import common.*;
import simulator.SimulationState.LastActive;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.abs;

public class Simulator {
    public static final int numFloors = 10; // change config in future but numFloors = BuildingConfig.numFloors()
    private final BuildingConfig buildingConfig;
    private MotionCommand motionCommand = MotionCommand.STOP;
    private ElevatorState elevatorState = new ElevatorState(0,0);
    private SimulationState simulationState;
    /// Simulated time in seconds, advanced on every step. Used to timestamp LastActive records.
    private double simTime = 0;
    /// Every change in alignment sensor state since the last time drainAlignmentChanges() was called.
    private List<AlignmentChange> alignmentChanges = new ArrayList<>();

    public Simulator(BuildingConfig buildingConfig) {
        this.buildingConfig = buildingConfig;
        int lower = sensorTriggered(SensorPlacement.LOWER);
        int upper = sensorTriggered(SensorPlacement.UPPER);
        this.simulationState = new SimulationState(
                elevatorState,
                motionCommand,
                carCollided(),
                lower,
                upper,
                simTime,
                makeLastActive(lower, LastActive.NEVER),
                makeLastActive(upper, LastActive.NEVER)
        );
        // Record the initial alignment state so the bus learns where the car starts.
        alignmentChanges.add(AlignmentChange.from(lower, upper));
    }

    /**
     * Helper that keeps the existing LastActive when a sensor is inactive or creates an updated LastActive.
     */
    private LastActive makeLastActive(int floor, LastActive previous) {
        return floor != 0 ? new LastActive(floor, simTime) : previous;
    }

    /**
     * Drains all changes since the last call.
     * @return All changes since the last call to drainAlignmentChanges().
     */
    public List<AlignmentChange> drainAlignmentChanges() {
        var drained = alignmentChanges;
        alignmentChanges = new ArrayList<>();
        return drained;
    }

    /**
     * Check if the shaftPlacement sensor on any floor is triggered by either cabin actuator.
     * I.e. if the UPPER sensor of floor number 7 is triggered, returns 7. If no floor's UPPER sensor is triggered,
     * returns 0.
     * Note: there are two ways you could define this, by the shaft sensor that's triggered or by the floor of the car
     * sensor that's triggered. We use the former, by the shaft sensor.
     * @param shaftPlacement Which shaft sensor (UPPER or LOWER) to check.
     * @return The floor whose shaftPlacement sensor is triggered by either car sensor, or 0 if none.
     */
    private int sensorTriggered(SensorPlacement shaftPlacement) {
        double pos = getElevatorState().pos();
        double tol = buildingConfig.sensorTolerance();
        for (int f = 1; f <= numFloors; f++) {
            double shaft = getSensorPos(f, shaftPlacement);
            for (SensorPlacement carPlacement : SensorPlacement.values()) {
                if (getSensorValue(getElevatorSensorPos(pos, carPlacement), shaft, tol)) {
                    return f;
                }
            }
        }
        return 0;
    }

    private double maxPos(){
        return (numFloors -1) * buildingConfig.floorToFloorHeight();
    }

    public boolean isAligned(){
        int upper = simulationState.upperSensorState();
        return upper != 0 && upper == simulationState.lowerSensorState();
    }

    private boolean carCollided(){
        boolean upperCollision = elevatorState.pos()>= maxPos() + buildingConfig.collisionOffset();
        boolean lowerCollision = elevatorState.pos()<= -1*buildingConfig.collisionOffset();
        return upperCollision || lowerCollision;
    }

    public void step(double dt, MotionCommand command) {
        this.motionCommand = command;

        // Advance simulated time;
        simTime += dt;

        // Update internal state via physics simulation according to the current command.
        ElevatorState nxt = updateElevatorState(elevatorState, dt, command);
        
        // Elevator shaft collision logic.
        // - NEVER MOVE AFTER A COLLISION.
        // - Notice we set position to be slightly beyond the comparison values because we are using doubles.
        if(nxt.pos() <= -1 *buildingConfig.collisionOffset()){
            nxt = new ElevatorState(-1*(buildingConfig.collisionOffset()+
                         buildingConfig.nudgeDistance()),0);
        }else if(nxt.pos() >= maxPos()+ buildingConfig.collisionOffset()){
            nxt = new ElevatorState(maxPos()+
                    buildingConfig.collisionOffset()+
                    buildingConfig.nudgeDistance(),0);
        }

        elevatorState = nxt;

        // Snapshot of state available for others to read. Last-active sensors (for drawing) carry forward from the
        // previous snapshot when a sensor isn't active this step.
        int lower = sensorTriggered(SensorPlacement.LOWER);
        int upper = sensorTriggered(SensorPlacement.UPPER);
        var nextSimState = new SimulationState(
                elevatorState,
                motionCommand,
                carCollided(),
                lower,
                upper,
                simTime,
                makeLastActive(lower, simulationState.lastLowerActive()),
                makeLastActive(upper, simulationState.lastUpperActive())
        );

        // Record alignment changes (for the bus).
        if (simulationState.lowerSensorState() != lower || simulationState.upperSensorState() != upper) {
            alignmentChanges.add(AlignmentChange.from(lower, upper));
        }

        simulationState = nextSimState;

        if(command == MotionCommand.NUDGE_UP || command == MotionCommand.NUDGE_DOWN){
            this.motionCommand = MotionCommand.STOP; // reset after step
        }
    }
    public void step(double dt){
        step(dt,motionCommand);
    }

    public void setMotionCommand(MotionCommand motionCommand) {
        this.motionCommand = motionCommand;
    }

    private double sensorOffset(SensorPlacement placement) {
        return switch (placement) {
            case UPPER -> buildingConfig.upperSensorOffset();
            case LOWER -> buildingConfig.lowerSensorOffset();
        };
    }
    private double getSensorPos(int floorNumber, SensorPlacement placement) {
        return (floorNumber-1)* buildingConfig.floorToFloorHeight() + sensorOffset(placement);
    }

    private double getElevatorSensorPos(double elevatorPos, SensorPlacement placement) {
        return elevatorPos + sensorOffset(placement);
    }

    private boolean getSensorValue(double pos1, double pos2, double tol) {
        return abs(pos1-pos2)<=tol;
    }

    public SimulationState getSimulationState() {
        return simulationState;
    }

    private ElevatorState updateElevatorState(ElevatorState currentState, double dt, MotionCommand command){
        return switch (command) {
            case STOP -> stopElevator(currentState,dt);
            case START_UP -> startElevator(currentState,dt, Direction.UP);
            case START_DOWN -> startElevator(currentState,dt, Direction.DOWN);
            case NUDGE_UP -> nudgeElevator(currentState, Direction.UP);
            case NUDGE_DOWN -> nudgeElevator(currentState,Direction.DOWN);
        };
    }

    private ElevatorState stopElevator(ElevatorState currentState, double dt) {
        double sign =1;

        
        if(currentState.velocity()>0)
            sign = -1;
        double acceleration = sign * buildingConfig.elevatorAcceleration();

        double vnext = currentState.velocity()+ acceleration*dt;
        double dx = currentState.velocity()*dt + (acceleration*dt*dt*0.5);
        if(currentState.velocity() == 0){return currentState;}
        if(currentState.velocity()*vnext<0){//overshooting detection
            double dt1 = -1*currentState.velocity()/acceleration;//time to velocity = 0
            vnext = 0;
            dx = currentState.velocity()*dt1 + (acceleration*dt1*dt1*0.5);//corrected dx using dt1
        }
        return new ElevatorState(currentState.pos()+dx, vnext);
    }

    private ElevatorState startElevator(ElevatorState currentState, double dt, Direction direction) {
        double maxSpeed = buildingConfig.elevatorMaxSpeed();
        double sign = 1;
        if(direction == Direction.DOWN)
            sign = -1;
        double acceleration = sign * buildingConfig.elevatorAcceleration();
        double vnext = currentState.velocity()+ acceleration*dt;

        double dx = currentState.velocity()*dt + (acceleration*dt*dt*0.5);

        if(abs(vnext)>maxSpeed){
            double dt1 = (sign*maxSpeed - currentState.velocity())/acceleration;
            double dt2 = dt - dt1;
            double dx1 = currentState.velocity()*dt1 + (acceleration*dt1*dt1*0.5);
            double dx2 = sign*maxSpeed*dt2;
            vnext = sign*maxSpeed;
            dx = dx1 + dx2;
        }
        return new ElevatorState(currentState.pos()+dx, vnext );
    }

    //it is an error to nudge if the velocity != 0.0
    private ElevatorState nudgeElevator(ElevatorState currentState, Direction direction) {
        if(currentState.velocity()!=0.0) {
            IO.println("it is an error to nudge if the velocity != 0.0");
            return currentState;
        }
        double sign = 1;
        switch (direction){
            case UP -> sign = 1;
            case DOWN -> sign = -1;
        }
        double pos = currentState.pos() + (sign* buildingConfig.nudgeDistance());
        return new ElevatorState(pos,0);
    }

    private ElevatorState getElevatorState(){
        return elevatorState;
    }

}
