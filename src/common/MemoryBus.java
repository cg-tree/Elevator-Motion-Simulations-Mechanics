package common;

import java.util.Queue;
import java.util.Set;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;

// if SimClock,MockManager,BusAdapter move to their own thread this needs more sophistication

public class MemoryBus implements SoftwareBusApi {
    // not thread safe
    private final Queue<WireMessage> inbox = new ArrayDeque<>();
    private final Set<List<Integer>> subs = new HashSet<>();
    private int nextID = 1;

    @Override 
    public int register(){
        return nextID ++;

    }

    @Override 
    public void subscribe(int id, int topic, int subtopic){
        subs.add(List.of(topic,subtopic));


    }

    @Override 
    public void publish(int id, Message message){
        WireMessage w = message.encode();
        if(subs.contains(List.of(w.topic(),w.subtopic()))){
            inbox.add(w);
        }


    }

    @Override 
    public Message get_msg(){
        WireMessage w = inbox.poll();
        return w == null ? null: Message.decode(w);

    }


    
}
