package gui;

import java.util.ArrayList;
import java.util.function.Supplier;
import common.BuildingConfig;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import simulator.ElevatorState;
import simulator.MotionCommand;
import simulator.SimulationState;

import static java.lang.Math.abs;

/**
 * Draws the position vs speed plot.
 */
public class Plot extends Canvas {

    private static final double WIDTH_PX = 600; //not sure about the sizes,,
    private static final double HEIGHT_PX = 600;
    private static final double NUM_FLOORS = 10;

    private final BuildingConfig cfg;
    State state;
    private final Supplier<ElevatorState> elevatorSource;
    private final Supplier<SimulationState> simulationSource;

    //[start, last, last, last]
    //[start, maxspeed, last, last]
    //[start, maxspeed, stop, last]
    private final SimulationState inflectionPoints[] = new SimulationState[4];

    private boolean wasMoving = false;

    public Plot(BuildingConfig cfg, Supplier<SimulationState> simulationSource) {
        super(WIDTH_PX, HEIGHT_PX);
        this.cfg = cfg;
        this.simulationSource = simulationSource;
        this.elevatorSource = ()->{return simulationSource.get().elevatorState();};
        for (int i = 0; i < 4; i++) {
            inflectionPoints[i] = simulationSource.get();//initialize points on plot
        }
        resetPlot(getGraphicsContext2D());
    }

    public void render() {
        updateInflectionPoints();
        GraphicsContext gc = getGraphicsContext2D();
        ElevatorState elevator = elevatorSource.get();

        double speed = elevator.velocity();
        double pos = elevator.pos();

        boolean isMoving = abs(speed) > 0.001;
        if (!wasMoving && isMoving) //clear plot when car moves again
            resetPlot(gc);
        wasMoving = isMoving;

        gc.save();

        double x = worldToSceneX(speed);
        double y = worldToSceneY(pos);
        drawPlot(gc, x, y);

        gc.restore();
    }

    private void drawPlot(GraphicsContext gc, double x, double y) {
        gc.save();
        gc.setFill(Color.BLUE);
        double ptSize = 2;
        gc.fillOval(x - (ptSize/2), y - (ptSize/2), ptSize, ptSize);
        gc.restore();
    }

    private void resetPlot(GraphicsContext gc) {
        gc.clearRect(0, 0, WIDTH_PX, HEIGHT_PX);

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, WIDTH_PX, HEIGHT_PX);

        gc.setStroke(Color.BLACK);
        gc.setFill(Color.BLACK);
        gc.setLineWidth(1);

        //x axis
        gc.strokeLine(20, HEIGHT_PX - 20, WIDTH_PX, HEIGHT_PX - 20);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("speed (m/s)", WIDTH_PX / 2, HEIGHT_PX - 10);

        //y axis
        gc.strokeLine(20, 0, 20, HEIGHT_PX - 20);
        gc.save();
        gc.translate(10, (HEIGHT_PX - 20) / 2);
        gc.rotate(-90);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("position (m)", 0, 0);

        gc.restore();
    }

    private double pixelsPerMeter() {
        double maxSpeed = cfg.elevatorMaxSpeed();
        double buildingHeight = cfg.floorToFloorHeight() * NUM_FLOORS;

        return Math.min(
                (this.getWidth() - 40) / maxSpeed,
                (this.getHeight() - 40) / buildingHeight
        );
    }

    /**
     *
     * inflectionPoints[] will never contain a SimulationState with MotionCommand == Nudge_*
     * inflectionPoints[0] is only ever updated when starting from a stop.
     * inflectionPoints[1,2] will contain points where the elevator speed is maximum, but
     *      not necessarily equal to MaxSpeed
     * inflectionPoints[3] is always updated to contain the latest point which is not a nudge
     *
     * Note some of this may look a little funny. It is largely due to the fact
     * that Simulation State has the motion command paired with the RESULTING
     * ElevatorState, NOT the INITIAL ElevatorState.
     * if last command was start_* and current command is stop then inflectionPoints[2]
     * has elevator state = last elevator state, the initial configuration when the Stop
     * command was recieved.
     * this is why the STOP case below only ever updates inflectionPoints[3]
     *
     * */
    private void updateInflectionPoints(){
        var next = simulationSource.get();
        double lastPos = inflectionPoints[3].elevatorState().pos();
        double lastVel = inflectionPoints[3].elevatorState().velocity();
        MotionCommand lastCmd = inflectionPoints[3].motionCommand();
        switch (next.motionCommand()){
            case STOP -> {
                inflectionPoints[3] = next;
                break;
            }
            case START_DOWN -> {
                if(lastCmd == MotionCommand.STOP || lastCmd == MotionCommand.START_UP){
                    inflectionPoints[0] = next;
                    inflectionPoints[1] = next;
                    inflectionPoints[2] = next;
                    inflectionPoints[3] = next;
                }else if (lastCmd == MotionCommand.START_DOWN) {
                    inflectionPoints[2] = next;
                    inflectionPoints[3] = next;
                    //update second point if we haven't reached max speed yet
                    if(abs(lastVel)< cfg.elevatorMaxSpeed()){
                        inflectionPoints[1] = next;
                    }
                }
                break;
            }
            case START_UP -> {
                if(lastCmd == MotionCommand.STOP || lastCmd == MotionCommand.START_DOWN){
                    inflectionPoints[0] = next;
                    inflectionPoints[1] = next;
                    inflectionPoints[2] = next;
                    inflectionPoints[3] = next;
                } else if (lastCmd == MotionCommand.START_UP) {
                    inflectionPoints[2] = next;
                    inflectionPoints[3] = next;
                    //update second point if we weren't at max speed last step
                    if(abs(lastVel)< cfg.elevatorMaxSpeed()){
                        inflectionPoints[1] = next;
                    }
                }
                break;
            }
            default -> {}
        }
    }
    public double worldToSceneY(double worldY) {
        return (HEIGHT_PX - 20) - (worldY * pixelsPerMeter());
    }

    public double worldToSceneX(double worldX) {
        return 20 + (worldX * pixelsPerMeter());
    }

    public record State(ElevatorState elevatorState) {}
}
