package gui;

import common.BuildingConfig;
import common.BuildingConfigFactory;
import common.MemoryBus;
import common.SoftwareBusApi;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import simulator.Simulator;
import motionmechanics.BusAdapter;
import motionmechanics.ElevatorMotion;
import motionmechanics.MockManager;


public class GuiMain extends Application {

    @Override
    public void start(Stage primaryStage) {
       

        BuildingConfig cfg = BuildingConfigFactory.getBuildingConfig();
        Simulator sim = new Simulator();
        ElevatorMotion motion = new ElevatorMotion(sim);
        MemoryBus bus = new MemoryBus();
        MockManager manager = new MockManager(bus, 1);
        BusAdapter adapter = new BusAdapter(bus, motion, 1);
        


        AppView appView = new AppView(cfg, sim::getSimulationState,motion);

        SimClock clock = new SimClock(appView::render);
        clock.add(manager); // manager drive car
        clock.add(adapter);
        clock.add(sim::step);
        clock.start();
        primaryStage.setOnCloseRequest(e-> clock.stop());
        Scene scene = new Scene(appView, 1200, 700); //original height: 900
        primaryStage.setTitle("Motion Simulation Mechanics");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    public static void main(String[] args){
        launch(args);
    }

}
