package elevatorcontroller;

public interface DoorApi {
    boolean isOpen();
    boolean isObstructed();
    boolean tryOpen();
    boolean tryClose();
}
