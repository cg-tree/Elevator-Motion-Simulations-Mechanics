package gui;

import common.BuildingConfig;
import javafx.scene.layout.*;

public class AppView extends BorderPane {
    public AppView(BuildingConfig cfg) {
        this.setBackground(new Background(new BackgroundFill(Theme.NEUTRAL_900, null, null)));

        // Border around the ViewportCanvas.
        StackPane frame = new StackPane();
        frame.setBorder(new Border(new BorderStroke(
                Theme.NEUTRAL_600,
                BorderStrokeStyle.SOLID,
                null,
                Theme.BORDER_MD
        )));
        frame.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        // The main ViewportCanvas where we draw everything.
        ViewportCanvas.State state = new ViewportCanvas.State(cfg.floorToFloorHeight() / 2);
        ViewportCanvas canvas = new ViewportCanvas(cfg, state);
        frame.getChildren().add(canvas);

        this.setCenter(frame);
    }
}
