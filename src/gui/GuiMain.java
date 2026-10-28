package gui;

import common.BuildingConfig;
import common.BuildingConfigFactory;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class GuiMain extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.show();

        BuildingConfig cfg = BuildingConfigFactory.getBuildingConfig();

        AppView appView = new AppView(cfg);
        Scene scene = new Scene(appView, 1200, 900);
        primaryStage.setTitle("Motion Simulation Mechanics");
        primaryStage.setScene(scene);
    }
}
