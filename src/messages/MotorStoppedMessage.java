package messages;

public record MotorStoppedMessage(boolean isStopped) implements BusMessage {
    @Override
    public int topic() {
        return Topics.STOPPED;
    }

    @Override
    public int[] body() {
        if(isStopped){return new int[]{1};}
        return new int[]{0};
    }

    public MotorStoppedMessage fromBody(int[] body) {
        return new MotorStoppedMessage(body[0] == 1);
    }
}
