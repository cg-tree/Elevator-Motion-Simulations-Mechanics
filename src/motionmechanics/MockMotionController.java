package motionmechanics;

import bus.Message;
import common.*;

import java.util.Random;
import java.util.UUID;

/**
 * This class acts like some controller sending commands to the motion mechanics system.
 */
public class MockMotionController implements Tickable {
    
    private final Random rng = new Random();
    private final SoftwareBusApi bus;
    private final UUID id;
    private final int elevatorNum;// 1-4

    //private final ElevatorMotionApi api;
    private int currentFloor = 1;
    private double t = 0;
    private Action nextAction = null;
    private Double nextActionAt = null;
    private Integer destinationFloor = null;

    public MockMotionController(SoftwareBusApi bus, int elevatorNum) {
        this.bus = bus;
        this.elevatorNum = elevatorNum;
        this.id = bus.register();
        bus.subscribe(id, Topic.CAR_DETECTION.encode(), elevatorNum);
    }

    private void send(MotionCommand cmd){
        bus.publish(id, new Message(cmd.topic().encode(), elevatorNum, (int)cmd.body()));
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
