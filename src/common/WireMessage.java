package common;

/**
 * An encoded message that can be sent or received on the software bus. Decodes to a Message.
 * @param id
 * @param topic
 * @param subtopic
 */
public record WireMessage(int id, int topic, int subtopic) {
}
