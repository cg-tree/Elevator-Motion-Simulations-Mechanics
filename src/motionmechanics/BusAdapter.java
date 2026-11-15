package motionmechanics;

import bus.Message;
import common.*;

import java.util.UUID;

public class BusAdapter implements Tickable {
    private final SoftwareBusApi bus;
    private final ElevatorMotionApi api;
    private final UUID id;
    private final int elevatorNum;

    public BusAdapter(SoftwareBusApi bus, ElevatorMotionApi api, int elevatorNum) {
        this.bus = bus;
        this.api = api;
        this.id = bus.register();
        this.elevatorNum = elevatorNum;
        bus.subscribe(id, Topic.MOTION_COMMAND.encode(), elevatorNum);
    }

    @Override
    public void tick(double dt) {
        Message m;
        while ((m = bus.getMsg(id, Topic.MOTION_COMMAND.encode(), elevatorNum)) != null) {
            MotionCommand cmd = MotionCommand.fromBody(m.body());
            IO.println("[BusAdapter] MotionCommand received: " + cmd);
            switch (cmd) {
                case START_UP -> api.start(Direction.UP);

                case START_DOWN -> api.start(Direction.DOWN);

                case STOP -> api.stop();

                case NUDGE_DOWN -> api.nudge(Direction.DOWN);

                case NUDGE_UP -> api.nudge(Direction.UP);
            }
        }
    }
}
