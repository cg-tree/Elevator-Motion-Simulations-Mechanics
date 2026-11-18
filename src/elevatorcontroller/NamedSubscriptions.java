package elevatorcontroller;

public class NamedSubscriptions {
    public final Subscription ElevatorCommandSub;
    public final Subscription DoorSub;

    /// Will be changed in the future once we have the real topics and values.
    private final int ElevatorCommandTopic = 55;
    private final int DoorTopic = 77;
    public NamedSubscriptions(final int ElevatorNumber){

        ElevatorCommandSub = new Subscription(ElevatorCommandTopic, ElevatorNumber);//betting the body will contain one of {PowerOn,PowerOff,GoTo,Service}
        DoorSub = new Subscription(DoorTopic, ElevatorNumber );//body is one of {OverWeight, NotOverweight,Obstructed,NotObstructed,FullyOpen,FullyClosed}
    }
    public Subscription[] getSubscriptions(){
        return new Subscription[]{ElevatorCommandSub, DoorSub};
    }
}
