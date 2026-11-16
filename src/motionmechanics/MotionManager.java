package motionmechanics;

import common.BuildingConfig;
import common.BuildingConfigFactory;
import common.SoftwareBusApi;
import simulator.Simulator;
import simulator.SimulatorApi;

/**
 * BusAdapter and ElevatorMotion have a race condition with Simulator, here we provide a
 * thread safe implementation of the MotionMechanics/Motor component, by executing data access
 * and modification sequentially in a loop.
 * */
public class MotionManager {
    public MotionManager(SoftwareBusApi bus, int elevatorNumber){
        var thread = new MotionManagerThread(bus, elevatorNumber);
        thread.run();
    }

    private class MotionManagerThread implements Runnable {
        private SoftwareBusApi bus;
        private int elevatorNumber;
        private double dtSeconds;
        private long timeLastNano;
        private Simulator simulator;
        private ElevatorMotion motion;
        private BusAdapter adapter;
        private MotionManagerThread(SoftwareBusApi bus, int elevatorNumber){
            this.bus = bus;
            this.elevatorNumber = elevatorNumber;
            simulator = new Simulator();
            motion = new ElevatorMotion(simulator);
            adapter = new BusAdapter(bus, motion, 1);
            timeLastNano = System.nanoTime();
            dtSeconds = 1e-3;
        }

        @Override
        public void run() {
            //need to publish somewhere in here.
            while (true){
                long now = System.nanoTime();
                double dt = ((double)(now - timeLastNano))/1e9;

                if(dt >= dtSeconds){
                    adapter.tick(dt);
                    simulator.step(dt);
                    timeLastNano = now;
                }
            }
        }
    }
}
