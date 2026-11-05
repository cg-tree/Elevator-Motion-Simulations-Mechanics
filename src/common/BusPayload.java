package common;

/**
 * The payload that's sent over the software bus, either a command (start, stop, etc.) or an elevator car sensor
 * detection.
 */
public sealed interface BusPayload permits MotionCommand, CarDetection {
    Topic topic();
    long body();

    static BusPayload decode(int topic, long body) {
        Topic decodedTopic = Topic.decode(topic);
        return switch (decodedTopic) {
            case MOTION_COMMAND -> MotionCommand.fromBody(body);
            case CAR_DETECTION -> CarDetection.fromBody(body);
        };
    }

    enum Topic {
        MOTION_COMMAND(100),
        CAR_DETECTION(101);

        private final int encoding;
        Topic(int encoding) { this.encoding = encoding; }

        public int encode() { return encoding; }
        public static Topic decode(int encoded) {
            for (Topic t : values()) {
                if (t.encoding == encoded) return t;
            }
            throw new IllegalArgumentException("Unrecognized topic " + encoded);
        }
    }
}
