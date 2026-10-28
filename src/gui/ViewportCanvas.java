package gui;

import common.BuildingConfig;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

public class ViewportCanvas extends Canvas {
    private static final double WIDTH_PX = 600;
    private static final double HEIGHT_PX = 600;
    private Dimensions dims;
    State state;

    public ViewportCanvas(BuildingConfig cfg, State state) {
        super(WIDTH_PX, HEIGHT_PX);
        this.state = state;
        this.dims = new Dimensions(cfg);
        render();
    }

    public void render() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.setStroke(Theme.NEUTRAL_500);

        gc.save();
        gc.translate(
                worldToSceneX(dims.sceneLeftToCarLeft()),
                worldToSceneY(state.carBottomWorldY() + dims.carHeight()));
        drawCar(gc);
        gc.restore();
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
        return state.carBottomWorldY() + dims.carHeight() + dims.carTopToSceneTop();
    }


    private void drawCar(GraphicsContext gc) {
        double ppm = pixelsPerMeter();
        gc.save();
        gc.setStroke(Theme.GREEN_600);
        gc.strokeRect(0, 0, dims.carWidth() * ppm, dims.carHeight() * ppm);
        gc.strokeText("CAR", 0, 0);
        gc.restore();
    }

    public record State(double carBottomWorldY) {
    }
}
