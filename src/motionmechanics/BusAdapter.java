package motionmechanics;

import bus.Message;
import common.*;
import messages.AlignmentMessage;

import java.util.UUID;

public class BusAdapter implements Tickable {
    private final SoftwareBusApi bus;
    private final ElevatorMotionApi motion;
    private final UUID id;
    private final int elevatorNum;

    public BusAdapter(SoftwareBusApi bus, ElevatorMotionApi motion, int elevatorNum) {
        this.bus = bus;
        this.motion = motion;
        this.id = bus.register();
        this.elevatorNum = elevatorNum;
        bus.subscribe(id, Topic.MOTION_COMMAND.encode(), elevatorNum);
    }

    @Override
    public void tick(double dt) {
        // Publish all alignment change events since we last ticked.
        for (AlignmentChange change : motion.drainAlignmentChanges()) {
            AlignmentMessage.ActiveSensors sensors = switch (change.active()) {
                case UPPER -> AlignmentMessage.ActiveSensors.UPPER;
                case LOWER -> AlignmentMessage.ActiveSensors.LOWER;
                case BOTH  -> AlignmentMessage.ActiveSensors.BOTH;
                // AlignmentMessage can't represent "no sensors active" at this point, but may need to be in the future.
                case NONE  -> null;
            };
            // Do nothing if the new sensor state is "no sensors active".
            if (sensors != null) {
                bus.publish(id, new AlignmentMessage(change.floor(), sensors).toMsg(elevatorNum));
            }
        }

        // Read all enqueued messages from the bus.
        Message m;
        while ((m = bus.getMsg(id, Topic.MOTION_COMMAND.encode(), elevatorNum)) != null) {
            MotionCommand cmd = MotionCommand.fromBody(m.body());
            IO.println("[BusAdapter] MotionCommand received: " + cmd);
            switch (cmd) {
                case START_UP -> motion.start(Direction.UP);

                case START_DOWN -> motion.start(Direction.DOWN);

                case STOP -> motion.stop();

                case NUDGE_DOWN -> motion.nudge(Direction.DOWN);

                case NUDGE_UP -> motion.nudge(Direction.UP);
            }
        }
    }
}
