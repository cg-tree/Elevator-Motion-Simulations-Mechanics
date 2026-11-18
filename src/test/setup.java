import bus.Router;
import bus.RouterMsg;
import bus.SoftwareBusWrapper;
import common.BuildingConfig;
import common.BuildingConfigFactory;
import common.SoftwareBusApi;
import motionmechanics.BusAdapter;
import motionmechanics.ElevatorMotion;
import motionmechanics.MockMotionController;
import motionmechanics.MotionManager;
import simulator.Simulator;

void main() throws IOException {
    SoftwareBusApi bus;
        new Router(7150);
        bus = new SoftwareBusWrapper();
    new MotionManager(bus, 1);

    MockMotionController manager = new MockMotionController(new SoftwareBusWrapper(), 1);
    while (true){manager.tick(0.01);}

}