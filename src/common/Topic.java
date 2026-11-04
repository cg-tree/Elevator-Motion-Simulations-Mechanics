package common;

import java.util.ArrayList;
import java.util.List;

/**
 * Encoding logic for the topic portion of a message sent over the software bus.
 *
 * Current scheme:
 * There are 25 possible values: 5 commands + 20 detections.
 * 0-4: commands.
 * 5 - 14: lower sensor detection.
 * 15 - 24: upper sensor detection.
 */
public final class Topic {
    private static final List<BusPayload> INDEX = buildIndex();

    private static List<BusPayload> buildIndex() {
        var t = new ArrayList<BusPayload>();

        t.addAll(List.of(
                MotionCommand.START_UP,
                MotionCommand.START_DOWN,
                MotionCommand.STOP,
                MotionCommand.NUDGE_UP,
                MotionCommand.NUDGE_DOWN
        ));      // 0–4

        for (var sensor : List.of(SensorPlacement.LOWER, SensorPlacement.UPPER))  // 5–14, 15–24
            for (int floor = 1; floor <= 10; floor++)
                t.add(new CarDetection(sensor, floor));

        return List.copyOf(t);
    }

    static int encode(BusPayload payload) {
        int i = INDEX.indexOf(payload);
        if (i < 0) throw new IllegalArgumentException("No topic for " + payload);
        return i;
    }

    static BusPayload decode(int i) {
        if (i < 0 || i >= INDEX.size())
            throw new IllegalArgumentException("Topic " + i + " out of range, must be between 0 and " + (INDEX.size() - 1));
        return INDEX.get(i);
    }
}
