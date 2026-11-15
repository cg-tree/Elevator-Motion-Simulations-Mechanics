

### Running the project

There are 3 separate processes:
- `bus/BusCommands`: the software bus router. You need to start this process first. After starting, type `start 7150`
in the terminal to start the router on port 7150. The other processes currently hardcode port 7150.
- `gui/GuiMain`: the motion mechanics system and GUI.
- `elevatorcontroller/MockElevatorController`: a development mock that sends commands to the motion mechanics subsystem.
