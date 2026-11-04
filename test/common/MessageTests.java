package common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

class MessageTests {
    private static final List<Integer> ALL_FLOORS = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
    private static final int SENDER_ID = 0;
    private static final int ELEVATOR_NUMBER = 1;

    private static List<CarDetection> allDetections() {
        List<CarDetection> detections = new ArrayList<>();
        for (int floor : ALL_FLOORS) {
            for (SensorPlacement sensor : SensorPlacement.values()) {
                detections.add(new CarDetection(sensor, floor));
            }
        }
        return detections;
    }

    private static List<BusPayload> allPayloads() {
        List<BusPayload> payloads = new ArrayList<>(List.of(MotionCommand.values()));
        payloads.addAll(allDetections());
        return payloads;
    }

    @Test
    void detectionRoundTrip() {
        for (CarDetection detection : allDetections()) {
            Message original = new Message(SENDER_ID, ELEVATOR_NUMBER, detection);
            Message roundTripped = Message.decode(original.encode());
            assertEquals(original, roundTripped, "round trip failed for " + detection);
        }
    }

    @Test
    void commandRoundTrip() {
        for (MotionCommand cmd : MotionCommand.values()) {
            Message original = new Message(SENDER_ID, ELEVATOR_NUMBER, cmd);
            Message roundTripped = Message.decode(original.encode());
            assertEquals(original, roundTripped, "round trip failed for " + cmd);
        }
    }

    @Test
    void allTopicsAreUnique() {
        List<BusPayload> payloads = allPayloads();

        var topics = payloads.stream()
                .map(p -> new Message(SENDER_ID, ELEVATOR_NUMBER, p).encode().topic())
                .collect(Collectors.toSet());

        assertEquals(payloads.size(), topics.size(), "duplicate topic");
    }
}
