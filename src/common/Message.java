package common;

// There are two message types (that we care about): MotionCommand and SensorDetection.
//     Bus ---{ MotionCommand }---> MotionMechanics
//     Bus <--{ CarDetection }----- MotionMechanics
//
// The Manager needs to encode MotionCommands and decode CarDetections.
// We (MotionMechanics) need to encode CarDetections and decode MotionCommands.


/**
 * A message sent or received on the software bus. Encodes to a WireMessage.
 * @param senderId
 * @param elevatorNumber
 * @param payload
 */
public record Message(int senderId, int elevatorNumber, BusPayload payload) {
    public WireMessage encode() {
        return new WireMessage(senderId, payload.topic().encode(), elevatorNumber, payload().body());
    }
    public static Message decode(WireMessage msg) {
        return new Message(msg.id(), msg.subtopic(), BusPayload.decode(msg.topic(), msg.body()));
    }
}
