package elevatorcontroller;

public sealed interface ElevatorCommand {
    /**
     * Directs the Elevator Controller to travel to the indicated floor.
     */
    record TravelTo(int floor) implements ElevatorCommand {}

    /**
     * Informs the Elevator Controller that a fire alarm is active.
     */
    record FireAlarmActive() implements ElevatorCommand {}

    /**
     * Informs the Elevator Controller that a fire alarm is no longer active.
     */
    record FireAlarmInactive() implements ElevatorCommand {}
}
