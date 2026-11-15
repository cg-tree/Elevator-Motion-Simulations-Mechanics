package elevatorcontroller;

import java.util.List;

public interface CabinApi {
    //**********************************//
    //************* MOTION *************//
    //**********************************//

    /**
     * Check if the cabin is in motion.
     */
    boolean isInMotion();

    /**
     * Get the floor where the cabin is, according to the midpoint of the cabin.
     */
    int currentFloor();

    /**
     * Direct the cabin to travel to the indicated floor.
     */
    void travelTo(int floor);

    //**********************************//
    //************* PANEL **************//
    //**********************************//

    /**
     * Get a list of all the floors that a passenger has requested travel to.
     */
    List<Integer> floorRequests();

    /**
     * Remove a floor from the request list, i.e. when the cabin arrives at that floor.
     */
    void removeFloorRequest(int floor);

    /**
     * Set the state of the fire alarm.
     */
    void setFireAlarm(boolean active);

    /**
     * Set the floor number displayed on the interior cabin panel.
     */
    void setFloorDisplay(int floor);

    /**
     * Check if the overweight sensor is active.
     */
    boolean isOverweight();

    /**
     * Check if the emergency override (e.g. firefighter key) is active.
     */
    boolean isEmergencyOverrideActive();
}
