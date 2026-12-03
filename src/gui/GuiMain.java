package gui;

import bus.SoftwareBusWrapper;
import common.BuildingConfig;
import common.BuildingConfigFactory;
import common.SoftwareBusApi;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import simulator.Simulator;
import motionmechanics.BusAdapter;
import motionmechanics.ElevatorMotion;


public class GuiMain extends Application {

    @Override
    public void start(Stage primaryStage) {
        BuildingConfig cfg = BuildingConfigFactory.getDefault();
        Simulator sim = new Simulator(cfg);
        ElevatorMotion motion = new ElevatorMotion(sim);
        String[] args = getParameters().getRaw().toArray(new String[0]);
        SoftwareBusApi bus = new SoftwareBusWrapper(SoftwareBusWrapper.portFromArgs(args));
        int elevatorNumber = args.length > 1 ? Integer.parseInt(args[1]) : 1;
        BusAdapter adapter = new BusAdapter(bus, motion, elevatorNumber);

        AppView appView = new AppView(cfg, sim::getSimulationState, motion);

        SimClock clock = new SimClock(appView::render);
        clock.add(adapter);
        clock.add(sim::step);
        clock.start();
        primaryStage.setOnCloseRequest(e-> clock.stop());
        Scene scene = new Scene(appView, 1200, 700); //original height: 900
        primaryStage.setTitle("Motion Simulation Mechanics - Elevator " + elevatorNumber);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    public static void main(String[] args){
        launch(args);
    }

}
