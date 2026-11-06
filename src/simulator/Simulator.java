package simulator;

import common.*;

//import java.util.ArrayList;
//import java.util.List;

import static java.lang.Math.abs;

public class Simulator implements SimulatorApi{

    
    public static final int numFloors = 10; // change config in future but numFloors = BuildingConfig.numFloors()
    private BuildingConfig buildingConfig = BuildingConfigFactory.getBuildingConfig();
    private MotionCommand motionCommand = MotionCommand.STOP;
    private ElevatorState elevatorState = new ElevatorState(0,0);
    private SimulationState simulationState = new SimulationState(elevatorState,
            motionCommand,
            carCollided(),
            upperFloorSensorTriggered(),
            lowerFloorSensorTriggered(),
            isAligned(),
            false);


    public int upperFloorSensorTriggered() {
        double elevatorPos = getElevatorState().pos();
        int floor = floorAt(elevatorPos);
        boolean triggered = false;
        double elevatorUpper = getElevatorSensorPos(elevatorPos, SensorPlacement.UPPER);
        double elevatorLower = getElevatorSensorPos(elevatorPos, SensorPlacement.LOWER);
        triggered = getSensorValue(elevatorLower,
                getSensorPos(floor,SensorPlacement.UPPER),
                buildingConfig.sensorTolerance());
        triggered = triggered || getSensorValue(elevatorUpper,
                getSensorPos(floor,SensorPlacement.UPPER),
                buildingConfig.sensorTolerance());
        if(triggered){ return floor;}
        return 0;
    }
    public int lowerFloorSensorTriggered() {
        double elevatorPos = getElevatorState().pos();
        int floor = floorAt(elevatorPos);
        boolean triggered = false;
        double elevatorUpper = getElevatorSensorPos(elevatorPos,SensorPlacement.UPPER);
        double elevatorLower = getElevatorSensorPos(elevatorPos, SensorPlacement.LOWER);
        triggered = getSensorValue(elevatorLower,
                getSensorPos(floor,SensorPlacement.LOWER),
                buildingConfig.sensorTolerance());
        triggered = triggered || getSensorValue(elevatorUpper,
                getSensorPos(floor,SensorPlacement.LOWER),
                buildingConfig.sensorTolerance());
        if(triggered){ return floor;}
        return 0;
    }

    private double maxPos(){
        return (numFloors -1) * buildingConfig.floorToFloorHeight();
    }
    private int floorAt(double pos){
        int f = 1 + (int) Math.floor(pos / buildingConfig.floorToFloorHeight());
        return f;
    }

    public boolean isAligned(){
        int upper = upperFloorSensorTriggered();
        int lower = lowerFloorSensorTriggered();
        if(upper==0 || lower == 0){
            return false;}
        else if (upper != lower) {
            return false;
        }
        return true;
    }
    private boolean carCollided(){

        boolean upperCollision = elevatorState.pos()>= maxPos() + buildingConfig.collisionOffset();
        boolean lowerCollision = elevatorState.pos()<= -1*buildingConfig.collisionOffset();
        return upperCollision || lowerCollision;
    }
    @Override
    public void step(double dt, MotionCommand command) {
        //Treat Nudge as Stop when car is in motion!
        if((elevatorState.velocity()!=0.0) &&
                ((command==MotionCommand.NUDGE_UP)||
                        (command == MotionCommand.NUDGE_DOWN))){
            command = MotionCommand.STOP;
        }

        ElevatorState nxt = updateElevatorState(elevatorState,dt, command);
        
        // elevator shaft collision logic
        // NEVER MOVE AFTER A COLLISION
        //notice we set position to be slightly beyond the comparison values
        //because we are using doubles
        if(nxt.pos() <= -1 *buildingConfig.collisionOffset()){
            nxt = new ElevatorState(-1*(buildingConfig.collisionOffset()+
                         buildingConfig.nudgeDistance()),0);
        }else if(nxt.pos() >= maxPos()+ buildingConfig.collisionOffset()){
            nxt = new ElevatorState(maxPos()+
                    buildingConfig.collisionOffset()+
                    buildingConfig.nudgeDistance(),0);

        }

        //stopped event
        boolean stopped = (nxt.velocity()==0.0) &&
                (elevatorState.velocity()!=0) &&
                (!simulationState.stopped()); //this should be redundant, included as a failsafe

        //floor sensor events
        int upper = 0;
        boolean setUpper = (elevatorState.pos()!=nxt.pos()) &&
                (simulationState.upperSensor()==0);
        if(setUpper){upper = upperFloorSensorTriggered();}
        int lower = 0;
        boolean setLower = (elevatorState.pos()!=nxt.pos()) &&
                (simulationState.lowerSensor()==0);
        if(setLower){lower = lowerFloorSensorTriggered();}

        //aligned event
        boolean aligned = isAligned() && (!getSimulationState().aligned());


        elevatorState = nxt;

        simulationState =  new SimulationState(elevatorState,
                motionCommand,
                carCollided(),//condition
                upper,//event
                lower,//event
                aligned,//event
                stopped);//event

        //this goes after reporting simstate so that we correctly report when we nudge,
        // and we don't nudge more than once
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

    @Override
    public double getSensorPos(int floorNumber, SensorPlacement placement) {
        double offset = buildingConfig.lowerSensorOffset();
        if (placement == SensorPlacement.UPPER){
            offset = buildingConfig.upperSensorOffset();
        }
        return (floorNumber-1)* buildingConfig.floorToFloorHeight() + offset;
    }

    @Override
    public double getElevatorSensorPos(double elevatorPos, SensorPlacement placement) {
        double offset = buildingConfig.lowerSensorOffset();
        if (placement == SensorPlacement.UPPER){
            offset = buildingConfig.upperSensorOffset();
        }
        return elevatorPos + offset;
    }

    @Override
    public boolean getSensorValue(double pos1, double pos2, double tol) {
        return abs(pos1-pos2)<=tol;
    }

    @Override
    public SimulationState getSimulationState() {
        return simulationState;
    }

    private ElevatorState updateElevatorState(ElevatorState currentState, double dt, MotionCommand command){

        switch (command){
            case STOP -> {return stopElevator(currentState,dt);}
            case START_UP -> {return startElevator(currentState,dt, Direction.UP);}
            case START_DOWN -> {return startElevator(currentState,dt, Direction.DOWN);}
            case NUDGE_UP -> {return nudgeElevator(currentState, Direction.UP);}
            case NUDGE_DOWN -> {return nudgeElevator(currentState,Direction.DOWN);}
        }
        return currentState;//should be unreachable, here to make java happy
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

    public ElevatorState getElevatorState(){
        return elevatorState;
    }

}
