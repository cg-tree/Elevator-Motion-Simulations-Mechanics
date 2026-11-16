package elevatorcontroller;

/**
 * API exposed by the Display virtual device. Used by the Elevator Controller.
 * The Display virtual device sends display information to other subsystems using the software bus.
 */
public interface DisplayApi {
    void overweightBuzzerChange(boolean active);
    void arrivalBeep(int floor);
    void locationChange(int newFloor);
    void directionChange(DirectionOfTravel newDirection);

    /**
     * Sort of duplicates our travel, but we need a STATIONARY case here.
     */
    enum DirectionOfTravel {
        UP,
        DOWN,
        STATIONARY
    }
}
