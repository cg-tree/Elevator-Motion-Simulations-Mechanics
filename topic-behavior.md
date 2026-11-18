This is a **draft** of how topics map to behaviors, and how behaviors can be composed of a small set of functions. organized by publisher.



Note: this just describes the body of the message. The elevator number goes in the subtopic which is not described here.

***Format:*** `<Publisher>.<TopicName>(<body>)`

### `ControlCenter.PowerOnElevator()`
Direct the elevator to power on.
behavior: elevator controller issues subscription to all relevant topics

### `ControlCenter.PowerOfElevator()`
Direct the elevator to power off.
behavior: discard the software bus, reinstantiate and subscribe to ControlCenter.PowerOnElevator()

### `ControlCenter.GoTo(int floor)`
Direct the elevator cabin to travel to the indicated floor. The door should not be opened on arrival.
behavior: close doors, set destination, then travel

### `ControlCenter.Service(int floor)`
Direct the elevator cabin to travel to the indicated floor and upon arrival, open the door.
behavior: ControlCenter.GoTo(int floor) then open doors

### `ElevatorController.Arrival(int floor, boolean stopped, Direction directionOfTravel)`
Elevator cabin arrived at the indicated floor. Cabin may still be in motion
- `stopped`: indicates if the cabin stopped at the floor or is still in motion (passing by).
- `directionOfTravel`: the direction the cabin was traveling in (UP or DOWN) before arrival.
behavior: when recv ElevatorMotion.Alignment(any) publish Arrival, ArrivalBeep, LocationChange, conditionally publish DirectionChange

### `ElevatorController.CloseDoor()`
Direct the elevator door to close.
behavior: close doors if not overweight or obstructed otherwise, reenqueue/put on stack

### `ElevatorController.OpenDoor()`
Direct the elevator door to open.
behavior: open doors if serviceFloor == alignmentFloor and stopped, otherwise reenqueue.

### `ElevatorController.ArrivalBeep(int floor)`
Notify the floor panel that an elevator cabin has arrived and an arrival beep should be played.
- The floor panel could instead listen for an `ElevatorController.Arrival` message, but Roman wanted us to send
this message.
behavior: publish

### `ElevatorController.OverweightBuzzerChange(boolean isOverweight)`
Tell the elevator cabin panel that the overweight sensor has changed state, and it should start/stop buzzing.
- The cabin panel could instead listen for a `Door.IsOverweight` message, but Roman wanted us to send this message.
behavior: publish

### `ElevatorController.LocationChange(int floor)`
Notification that the elevator cabin has changed floors.
behavior: publish

### `ElevatorController.DirectionChange(DirectionOfTravel direction)`
Notification that the elevator cabin has changed direction of travel.
- `DirectionOfTravel = UP | DOWN | STATIONARY`
behavior: publish

### `Door.FullyOpen()`
Notification that the elevator door is now fully open.
behavior: none?

### `Door.FullyClosed()`
Notification that the elevator door is now fully closed.
behavior: proceed to destination(which may be current floor)

### `Door.Overweight(boolean active)`
Notification that the door's overweight sensor is now active or inactive.
behavior: republish
### `Door.Obstructed(boolean active)`
Notification that the door's obstruction sensor is now active or inactive.
behavior: republish
