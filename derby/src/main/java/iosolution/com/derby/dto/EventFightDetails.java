package iosolution.com.derby.dto;

import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.Fights;

public class EventFightDetails {

    private Events event;
    private Fights fight;

    public EventFightDetails() {
    }

    public EventFightDetails(Events event, Fights fight) {
        this.event = event;
        this.fight = fight;
    }

    public Events getEvent() {
        return event;
    }

    public void setEvent(Events event) {
        this.event = event;
    }

    public Fights getFight() {
        return fight;
    }

    public void setFight(Fights fight) {
        this.fight = fight;
    }
}