package common;

/**
 * The payload that's sent over the software bus, either a command (start, stop, etc.) or an elevator car sensor
 * detection. This info is encoded in the "topic" field of the message sent over the bus.
 */
public sealed interface BusPayload permits MotionCommand, CarDetection {
}
