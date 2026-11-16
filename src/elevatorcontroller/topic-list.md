This is a **draft** list of all topics we care about, organized by publisher.

Mostly trying to write down everything in one place as I run across topics.

Many of these we will need to coordinate with other teams. Just trying to get something down.

Note: this just describes the body of the message. The elevator number goes in the subtopic which is not described here.

***Format:*** `<Publisher>.<TopicName>(<body>)`

### `ControlCenter.PowerOnElevator()`
Direct the elevator to power on.

### `ControlCenter.PowerOfElevator()`
Direct the elevator to power off.

### `ControlCenter.GoTo(int floor)`
Direct the elevator cabin to travel to the indicated floor. The door should not be opened on arrival.

### `ControlCenter.Service(int floor)`
Direct the elevator cabin to travel to the indicated floor and upon arrival, open the door.

### `ElevatorController.Arrival(int floor, boolean stopped, Direction directionOfTravel)`
Elevator cabin arrived at the indicated floor. Cabin may still be in motion
- `stopped`: indicates if the cabin stopped at the floor or is still in motion (passing by).
- `directionOfTravel`: the direction the cabin was traveling in (UP or DOWN) before arrival.

### `ElevatorController.CloseDoor()`
Direct the elevator door to close.

### `ElevatorController.OpenDoor()`
Direct the elevator door to open.

### `ElevatorController.ArrivalBeep(int floor)`
Notify the floor panel that an elevator cabin has arrived and an arrival beep should be played.
- The floor panel could instead listen for an `ElevatorController.NotifyArrival` message, but Roman wanted us to send
this message.

### `ElevatorController.OverweightBuzzerChange(boolean isOverweight)`
Tell the elevator cabin panel that the overweight sensor has changed state, and it should start/stop buzzing.
- The cabin panel could instead listen for a `Door.IsOverweight` message, but Roman wanted us to send this message.

### `ElevatorController.LocationChange(int floor)`
Notification that the elevator cabin has changed floors.

### `ElevatorController.DirectionChange(DirectionOfTravel direction)`
Notification that the elevator cabin has changed direction of travel.
- `DirectionOfTravel = UP | DOWN | STATIONARY`

### `Door.FullyOpen()`
Notification that the elevator door is now fully open.

### `Door.FullyClosed()`
Notification that the elevator door is now fully closed.

### `Door.Overweight(boolean active)`
Notification that the door's overweight sensor is now active or inactive.

### `Door.Obstructed(boolean active)`
Notification that the door's obstruction sensor is now active or inactive.
