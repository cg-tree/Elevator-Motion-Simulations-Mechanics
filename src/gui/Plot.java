package gui;

import java.util.function.Supplier;
import common.BuildingConfig;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;
import simulator.ElevatorState;
import common.MotionCommand;
import simulator.SimulationState;

import static java.lang.Math.abs;

/**
 * Draws the position vs speed plot.
 */
public class Plot extends Canvas {

    private static Rectangle2D screenBound = Screen.getPrimary().getVisualBounds();
    private static final double WIDTH_PX = screenBound.getWidth()/2; //not sure about the sizes -> technically could be 4 instances so 4th of screen ?
    private static final double HEIGHT_PX = screenBound.getHeight()/2;
    
    private static final double zoom = 1.5;
    private double width = HEIGHT_PX - (HEIGHT_PX/3);
    private double height = (width + width / 3) ;
    private static final double NUM_FLOORS = 10;
    

    private final BuildingConfig cfg;
    private final Supplier<ElevatorState> elevatorSource;
    private final Supplier<SimulationState> simulationSource;

    //[start, last, last, last]
    //[start, maxspeed, last, last]
    //[start, maxspeed, stop, last]
    private final SimulationState inflectionPoints[] = new SimulationState[4];

    public Plot(BuildingConfig cfg, Supplier<SimulationState> simulationSource) {
        super(WIDTH_PX, HEIGHT_PX);
        this.cfg = cfg;
        this.simulationSource = simulationSource;
        this.elevatorSource = ()->{return simulationSource.get().elevatorState();};
        for (int i = 0; i < 4; i++) {
            inflectionPoints[i] = simulationSource.get();//initialize points on plot
        }
        resetPlot(getGraphicsContext2D(),width,height);
    }

    public void render() {
        updateInflectionPoints();
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, WIDTH_PX, HEIGHT_PX);
        // Sharing middle of screen with the car sim so seam = 300, hscale = 0.7, 0.5 = shear
        gc.save();
        double hsc = 0.7;
        double sh = 0.5;
        double seamx = WIDTH_PX/2; // middle of window
        double seamy = HEIGHT_PX/2;
        //true size after shear?
        
        // 3D VIEW (comment out for flat view)
        // gc.transform(new javafx.scene.transform.Affine(hsc,0, seamx - ((width) * hsc),
        //                                                sh,1, seamy - height/2
        // ));
        
        // 2D flat graph UNCOMMENT
         gc.transform(new javafx.scene.transform.Affine(hsc,0, seamx - ((width) * hsc),
                                                       0,1, seamy - height/2
        ));

        resetPlot(gc,width,height);
        drawInflectionPointPlot(gc,width,height);
        gc.restore();
    }

    private void resetPlot(GraphicsContext gc, double width, double height) {
        //gc.clearRect(0, 0, WIDTH_PX, HEIGHT_PX);
        //HEIGHT_PX = screenBound.getHeight()/4;

        
        double startx = width  * 0.15;
        double starty = height * 0;
        double bottomY= height * 0.95;

        

        double maxSpeed = cfg.elevatorMaxSpeed();
        double maxX = worldToSceneX(maxSpeed,width);
        double buildingHeight = cfg.floorToFloorHeight() * (NUM_FLOORS-1);
        double maxY = worldToSceneY(buildingHeight,height);

        gc.setFill(Theme.NEUTRAL_800);
        //gc.fillRect(startx,starty, width -startx - (width * 0.05),bottomY - starty);
        
       

        gc.setStroke(Theme.NEUTRAL_500);
        gc.setLineWidth(1);
        gc.strokeLine(startx,bottomY,width - (width * 0.05), bottomY);// x axis
        gc.strokeLine(startx,bottomY,-width - (width * 0.05), bottomY);
        gc.strokeLine(startx,bottomY,startx,starty);// y axis

        //floor marks
        double h = cfg.floorToFloorHeight();
        for (int i = 1; i<= 10; i++) {
            double floor = (i-1)*h;
            double sy = worldToSceneY(floor,height);

            if (sy >= starty && sy <= bottomY) {
                
                gc.strokeLine(startx- 5, sy, startx, sy);
                gc.save();
                gc.setFont(Theme.FONT_MONO_SM);
                gc.setFill(Theme.NEUTRAL_400);
                gc.fillText("f" + i, startx -6, sy + 3);
                gc.restore();
            }
        }

        //x axis label
        gc.save();
        gc.setFont(Theme.FONT_MONO_SM);
        gc.setFill(Theme.PRIMARY_TEXT_COLOR);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("speed (m/s)", width / 2 - (width/3), bottomY +  (height * 0.08));
        gc.restore();

        //y axis label
        gc.save();
        gc.setFont(Theme.FONT_MONO_SM);
        gc.setFill(Theme.PRIMARY_TEXT_COLOR);
        gc.translate(startx , starty);//(starty + bottomY));
        //gc.rotate(-90);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("position (m)",0,-(height * 0.08));
        gc.restore();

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

    private void drawInflectionPointPlot(GraphicsContext gc,double width, double height) {
        
        gc.setStroke(Theme.GREEN_400);
        gc.setLineWidth(2);

        double x = worldToSceneX(inflectionPoints[0].elevatorState().velocity(),width);
        double y = worldToSceneY(inflectionPoints[0].elevatorState().pos(),height);

        gc.beginPath();
        gc.moveTo(x, y);

        for (int i = 1; i <= 3; i++) {
            x = worldToSceneX(inflectionPoints[i].elevatorState().velocity(),width);
            y = worldToSceneY(inflectionPoints[i].elevatorState().pos(),height);
            gc.lineTo(x, y);
        }

        gc.stroke();
        
    }


    /*  private double pixelsPerMeterX() {
        double maxSpeed = cfg.elevatorMaxSpeed();
        double width = (WIDTH_PX/2.0) - 20.0;
        return width/maxSpeed;
    }

    private double pixelsPerMeterY() {
        double buildingHeight = cfg.floorToFloorHeight() * NUM_FLOORS;
        double height = HEIGHT_PX - 40.0;
        return height/buildingHeight;
    }
    */

    public double worldToSceneY(double worldY,double graphHeight) {
        double top = graphHeight * 0;
        double bottomy = graphHeight * 0.9;
        
        double buildingHeight = cfg.floorToFloorHeight() * (NUM_FLOORS - 1 );

        double pixelsPerMeterY = worldY/buildingHeight;
        
        return bottomy- pixelsPerMeterY * (bottomy - top);
    }

    public double worldToSceneX(double worldX,double graphWidth) {
        
        double startx = graphWidth * 0.15;
        double usableW = graphWidth - startx - (graphWidth* 0.05);
        double maxSpeed = cfg.elevatorMaxSpeed();
        double pixelsPerMeterX = usableW/maxSpeed;


        
        return startx + (worldX * pixelsPerMeterX);
    }
}
