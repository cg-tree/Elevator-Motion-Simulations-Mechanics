package motionmechanics;

import common.BusPayload;
import common.Direction;
import common.ElevatorMotionApi;
import common.Message;
import common.MotionCommand;
import common.SoftwareBusApi;
import common.Tickable;

import java.util.Random;

/**
 * This class acts like a Manager would to demonstrate and test the project.
 */
public class MockManager implements Tickable {
    
    private final Random rng = new Random();
    private final SoftwareBusApi bus;
    private final int id;
    private final int elevatorNum;// 1-4

    //private final ElevatorMotionApi api;
    private int currentFloor = 1;
    private double t = 0;
    private Action nextAction = null;
    private Double nextActionAt = null;
    private Integer destinationFloor = null;

    public MockManager(SoftwareBusApi bus, int elevatorNum) {
        this.bus = bus;
        this.elevatorNum = elevatorNum;
        this.id = bus.register();
        bus.subscribe(id,BusPayload.Topic.CAR_DETECTION.encode(), elevatorNum);
    }

    private void send(MotionCommand cmd){
        bus.publish(id, new Message(id,elevatorNum,cmd));
    }

    @Override
    public void tick(double dt) {
        t += dt;
        if (nextAction == null) {
            randomAction();
            return;
        }

        // The - dt / 2 avoids an action running 1 time step late due to floating point error.
        if (t < nextActionAt - dt / 2) {
            return;
        }
        switch (nextAction) {
            case STOP -> {
                send(MotionCommand.STOP);
                nextAction = Action.WAIT;
                nextActionAt = t + 1;
            }
            case WAIT -> {
                // Update the state keeping track of where the elevator is.
                currentFloor = destinationFloor;
                destinationFloor = null;
                nextAction = null;
                nextActionAt = null;
                randomAction();
            }
        }
    }

    private void randomAction() {
        if (rng.nextBoolean()) {
            nextAction = Action.WAIT;
            nextActionAt = t + 1;
            destinationFloor = currentFloor;
        } else {
            travelToFloor(rng.nextInt(1, 11));
        }
    }

    private void travelToFloor(int destFloor) {
        if (destFloor < 1 || 10 < destFloor || destFloor == currentFloor) {
            return;
        }
        destinationFloor = destFloor;
        int nFloors = Math.abs(currentFloor - destFloor);
        Direction dir = (currentFloor - destFloor) > 0 ? Direction.DOWN : Direction.UP;
        travel(dir, nFloors);
    }

    private void travel(Direction dir, int nFloors) {
        if (nextAction != null) {
            // Disallow a new action until the current one has finished.
            return;
        }

        if(dir == Direction.UP){
            send(MotionCommand.START_UP);

        }else if(dir == Direction.DOWN){
            send(MotionCommand.START_DOWN);
        }
        nextAction = Action.STOP;
        nextActionAt = t + nFloors;
    }

    private enum Action { STOP, WAIT }
}
