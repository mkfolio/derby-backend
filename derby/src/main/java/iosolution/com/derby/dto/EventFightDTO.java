package iosolution.com.derby.dto;

import iosolution.com.derby.entity.Fights;

import java.util.List;

public class EventFightDTO {

    private int eventId;
    private List<Fights> fights;

    public EventFightDTO() {
    }

    public EventFightDTO(int eventId, List<Fights> fights) {
        this.eventId = eventId;
        this.fights = fights;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public List<Fights> getFights() {
        return fights;
    }

    public void setFights(List<Fights> fights) {
        this.fights = fights;
    }
}
