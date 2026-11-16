package elevatorcontroller;

public interface DoorApi {
    boolean isOpen();
    boolean isObstructed();
    boolean open();
    boolean close();
}
