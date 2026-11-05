package common;

public interface SoftwareBusApi {
        int register();
        void subscribe(int id, int topic, int subtopic);
        void publish(int id, Message message);
        Message get_msg();

}
