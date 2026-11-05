package motionmechanics;

import common.BusPayload;
import common.Direction;
import common.ElevatorMotionApi;
import common.Message;
import common.MotionCommand;
import common.SoftwareBusApi;
import common.Tickable;

public class BusAdapter implements Tickable {
    private final SoftwareBusApi bus;
    private final ElevatorMotionApi api;
    private final int id;

    public BusAdapter(SoftwareBusApi bus, ElevatorMotionApi api, int elevatorNum){
        this.bus = bus;
        this.api = api;
        this.id = bus.register();
        bus.subscribe(id,BusPayload.Topic.MOTION_COMMAND.encode(), elevatorNum);

    }

    @Override 
    public void tick(double dt){
        Message m;
        while (( m = bus.get_msg())!= null){
            // if its a motion command 
            if(m.payload() instanceof MotionCommand cmd){
                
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
    
}
