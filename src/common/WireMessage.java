package common;

/**
 * An encoded message that can be sent or received on the software bus. Decodes to a Message.
 * @param id
 * @param topic
 * @param subtopic
 * @param body 8 byte integer encoded contents.
 */
public record WireMessage(int id, int topic, int subtopic, long body) {
}
