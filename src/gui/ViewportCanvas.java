package gui;

import java.util.function.Supplier;
import common.BuildingConfig;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;
import simulator.ElevatorState;
import simulator.SimulationState;
import simulator.Simulator;

public class ViewportCanvas extends Canvas {
    
    private static Rectangle2D screenBound = Screen.getPrimary().getVisualBounds();
    private static final double WIDTH_PX = screenBound.getWidth()/2; //technically could be 4 instances so 4th of screen
    private static final double HEIGHT_PX = screenBound.getHeight()/2;
    private double width = HEIGHT_PX / 2;
    private double height = width + (width / 3);
    private final Supplier<ElevatorState> elevator;
    private final Supplier<SimulationState> simulationState;

    private final BuildingConfig cfg;
    private Dimensions dims;
    //State state;
    private double carBottomWorldY;

    public ViewportCanvas(BuildingConfig cfg, Supplier<SimulationState> simulationState) {
        super(WIDTH_PX, HEIGHT_PX);
        this.cfg = cfg;
        this.simulationState = simulationState;

        this.elevator = ()->{return simulationState.get().elevatorState();};
        this.dims = new Dimensions(cfg);
        render();
    }

    public void render() {

        carBottomWorldY = elevator.get().pos();
        GraphicsContext gc = getGraphicsContext2D();
        gc.save();

        double hsc = 0.7;
        double sh = -0.5;
        double seamx = WIDTH_PX/2; // middle of window
        double seamy = HEIGHT_PX/2;
        gc.transform(new javafx.scene.transform.Affine(hsc,0, seamx - ((width) * hsc),
                                                       sh,1, seamy - ( height * sh)
        ));

        gc.setFill(Theme.NEUTRAL_800);
        //gc.fillRect(0,0,WIDTH_PX,HEIGHT_PX); 


        drawFloors(gc,width,height);
        drawCar(gc,width,height);
        gc.restore();
    }

    private void drawFloors(GraphicsContext gc,double width, double height){
        double h = cfg.floorToFloorHeight();
        double sensLength= 20;

        gc.setFont(Theme.FONT_MONO_SM);
        gc.setTextAlign(TextAlignment.LEFT);
        
        for(int i =1; i<= Simulator.numFloors; i ++){
            double floorWorldY = ( i - 1) * h;
            double sy = worldToSceneY(floorWorldY);

            gc.setStroke(Theme.NEUTRAL_500);
            gc.setLineWidth(2);
            gc.strokeLine(0, sy, width, sy);
            gc.setFill(Theme.NEUTRAL_400);
            gc.fillText("FLOOR " + i, 8, sy-6);

            // sensor little things on the shaft
            gc.setStroke(Theme.YELLOW_500);
            gc.setLineWidth(3);
            for(double offset : new double []{cfg.lowerSensorOffset(), cfg.upperSensorOffset()}){
                double y = worldToSceneY(floorWorldY + offset);
                gc.strokeLine(0,y,sensLength,y);
                gc.strokeLine(getWidth() - sensLength, y ,getWidth(), y);

            }
        }
    }

    private void drawCar(GraphicsContext gc, double width, double height) {
        double ppm = pixelsPerMeter();
        double x = worldToSceneX(dims.sceneLeftToCarLeft());
        double y = worldToSceneY(carBottomWorldY+dims.carHeight());
        double w = dims.carWidth() * ppm;
        double hgt = dims.carHeight() * ppm;

        //gc.save();
        gc.setFill(Theme.NEUTRAL_700);
        gc.fillRect(x, y, w, hgt);
        gc.setStroke(Theme.GREEN_600);
        gc.setLineWidth(2);
        gc.strokeRect(x, y, w, hgt);

        gc.setFill(Theme.GREEN_400);
        gc.setFont(Theme.FONT_MONO_MD);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("CAR", x + w / 2, y + hgt / 2);

        //sensor
        gc.setStroke(Theme.RED_400);
        gc.setLineWidth(3);
        for (double offset : new double[]{cfg.lowerSensorOffset(), cfg.upperSensorOffset()}) {
            double sy = worldToSceneY(carBottomWorldY + offset);
            gc.strokeLine(x, sy, x + w, sy);
        }
    }

    private double pixelsPerMeter() {
        return Math.min(
                this.getWidth() / dims.viewportWidth(),
                this.getHeight() / dims.viewportHeight()
        );
    }

    public double worldToSceneY(double worldY) {
        return (viewportTopWorldY() - worldY) * pixelsPerMeter();
    }

    public double worldToSceneX(double worldX) {
        return worldX * pixelsPerMeter();
    }

    public double viewportTopWorldY() {
        return carBottomWorldY + dims.carHeight() + dims.carTopToSceneTop();
    }


    

   
}
