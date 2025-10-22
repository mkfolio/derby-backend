package iosolution.com.derby.dto;

import iosolution.com.derby.entity.Events;

import java.util.Date;

public class EventDetails {

    private int eventId;
    private String eventName;
    private Date eventSchedule;
    private int eventNumberOfFights;
    private String eventStatusName;
    private Date eventRegistered;

    public EventDetails() {
    }

    public EventDetails(Events events){

        this.eventId = events.getEventId();
        this.eventName = events.getEventName();
        this.eventSchedule = events.getEventSchedule();
        this.eventNumberOfFights = events.getEventNumberOfFights();
        this.eventStatusName = events.getEventStatusName();
        this.eventRegistered = events.getEventRegistered();

    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public Date getEventSchedule() {
        return eventSchedule;
    }

    public void setEventSchedule(Date eventSchedule) {
        this.eventSchedule = eventSchedule;
    }

    public int getEventNumberOfFights() {
        return eventNumberOfFights;
    }

    public void setEventNumberOfFights(int eventNumberOfFights) {
        this.eventNumberOfFights = eventNumberOfFights;
    }

    public String getEventStatusName() {
        return eventStatusName;
    }

    public void setEventStatusName(String eventStatusName) {
        this.eventStatusName = eventStatusName;
    }

    public Date getEventRegistered() {
        return eventRegistered;
    }

    public void setEventRegistered(Date eventRegistered) {
        this.eventRegistered = eventRegistered;
    }
}
