package common;

public enum MotionCommand {
    START_UP(0),
    START_DOWN(1),
    STOP(2),
    NUDGE_UP(3),
    NUDGE_DOWN(4);

    public final int encoding;
    MotionCommand(int encoding) { this.encoding = encoding; }

    public Topic topic() {
        return Topic.MOTION_COMMAND;
    }

    public int body() {
        return encoding;
    }

    public static MotionCommand fromBody(int body) {
        for (MotionCommand cmd : values()) {
            if (cmd.encoding == body) return cmd;
        }
        throw new IllegalArgumentException("Unrecognized encoded MotionCommand body: " + body);
    }
}
