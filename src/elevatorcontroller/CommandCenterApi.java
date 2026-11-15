package elevatorcontroller;

import java.util.Optional;

public interface CommandCenterApi {
    /**
     * Publish a notification that the cabin has moved from one floor to another. The cabin may still be in motion.
     */
    void transitted(int fromFloor, int toFloor);

    /**
     * Publish a notification that the cabin has come to a complete stop at the indicated floor.
     */
    void arrived(int floor);

    /**
     * Publish a notification that the cabin door was opened at the indicated floor.
     */
    void opened(int floor);

    /**
     * Publish a notification that a passenger requested travel to the indicated floor.
     */
    void floorRequested(int floor);

    /**
     * Publish a notification that the emergency override (i.e. firefighter key) has changed to the indicated state.
     */
    void emergencyOverrideChange(boolean active);

    /**
     * Publish a notification that the overload sensor has changed to the indicated state.
     */
    void overloadChange(boolean active);

    /**
     * Consume one command sent from the Command Center if it is available. Removes the command from the message queue.
     * Returns an empty optional if no commands are enqueued.
     */
    Optional<ElevatorCommand> receiveCommand();
}
