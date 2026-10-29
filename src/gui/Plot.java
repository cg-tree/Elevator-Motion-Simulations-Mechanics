package gui;

import java.util.function.Supplier;
import common.BuildingConfig;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import simulator.ElevatorState;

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

    private boolean wasMoving = false;

    public Plot(BuildingConfig cfg, Supplier<ElevatorState> elevatorSource) {
        super(WIDTH_PX, HEIGHT_PX);
        this.cfg = cfg;
        this.elevatorSource = elevatorSource;
        resetPlot(getGraphicsContext2D());
    }

    public void render() {
        GraphicsContext gc = getGraphicsContext2D();
        ElevatorState elevator = elevatorSource.get();

        double speed = elevator.velocity();
        double pos = elevator.pos();

        boolean isMoving = Math.abs(speed) > 0.001;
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

    public double worldToSceneY(double worldY) {
        return (HEIGHT_PX - 20) - (worldY * pixelsPerMeter());
    }

    public double worldToSceneX(double worldX) {
        return 20 + (worldX * pixelsPerMeter());
    }

    public record State(ElevatorState elevatorState) {}
}
