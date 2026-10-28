package simulator;

import common.BuildingConfig;
import common.BuildingConfigFactory;
import motionmechanics.Direction;

import static java.lang.Math.abs;

public class Simulator implements SimulatorApi{
    BuildingConfig buildingConfig = BuildingConfigFactory.getBuildingConfig();
    @Override
    public SimulationState step(double dt, MotionCommand command) {
        return null;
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
        if(currentState.velocity()*vnext<0){//overshooting detection
            double dt1 = -1*currentState.velocity()/acceleration;//time to velocity = 0
            vnext = 0;
            dx = currentState.velocity()*dt1 + (acceleration*dt*dt*0.5);//corrected dx using dt1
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
}
