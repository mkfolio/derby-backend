package iosolution.com.derby.dto;

import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.Fights;

import java.math.BigDecimal;
import java.util.Date;

public class FightDetails {

    private int fightId;
    private int fightNumber;
    private int eventId;
    private BigDecimal fightMeronAmount;
    private BigDecimal fightMeronPayout;
    private BigDecimal fightWalaAmount;
    private BigDecimal fightWalaPayout;
    private String bettingStatusName;
    private String fightStatusName;
    private String fightWinner;
    private Date fightStartDate;

    public FightDetails() {
    }

    public FightDetails(Fights fights) {
        this.fightId = fights.getFightId();
        this.fightNumber = fights.getFightNumber();
        this.eventId = fights.getEventId().getEventId(); // Assuming getEventId() returns an Events object with getEventId() method
        this.fightMeronAmount = fights.getFightMeronAmount();
        this.fightMeronPayout = fights.getFightMeronPayout();
        this.fightWalaAmount = fights.getFightWalaAmount();
        this.fightWalaPayout = fights.getFightWalaPayout();
        this.bettingStatusName = fights.getBettingStatusName();
        this.fightStatusName = fights.getFightStatusName();
        this.fightWinner = fights.getFightWinner();
        this.fightStartDate = fights.getFightStartDate();
    }

    public int getFightId() {
        return fightId;
    }

    public void setFightId(int fightId) {
        this.fightId = fightId;
    }

    public int getFightNumber() {
        return fightNumber;
    }

    public void setFightNumber(int fightNumber) {
        this.fightNumber = fightNumber;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public BigDecimal getFightMeronAmount() {
        return fightMeronAmount;
    }

    public void setFightMeronAmount(BigDecimal fightMeronAmount) {
        this.fightMeronAmount = fightMeronAmount;
    }

    public BigDecimal getFightMeronPayout() {
        return fightMeronPayout;
    }

    public void setFightMeronPayout(BigDecimal fightMeronPayout) {
        this.fightMeronPayout = fightMeronPayout;
    }

    public BigDecimal getFightWalaAmount() {
        return fightWalaAmount;
    }

    public void setFightWalaAmount(BigDecimal fightWalaAmount) {
        this.fightWalaAmount = fightWalaAmount;
    }

    public BigDecimal getFightWalaPayout() {
        return fightWalaPayout;
    }

    public void setFightWalaPayout(BigDecimal fightWalaPayout) {
        this.fightWalaPayout = fightWalaPayout;
    }

    public String getBettingStatusName() {
        return bettingStatusName;
    }

    public void setBettingStatusName(String bettingStatusName) {
        this.bettingStatusName = bettingStatusName;
    }

    public String getFightStatusName() {
        return fightStatusName;
    }

    public void setFightStatusName(String fightStatusName) {
        this.fightStatusName = fightStatusName;
    }

    public String getFightWinner() {
        return fightWinner;
    }

    public void setFightWinner(String fightWinner) {
        this.fightWinner = fightWinner;
    }

    public Date getFightStartDate() {
        return fightStartDate;
    }

    public void setFightStartDate(Date fightStartDate) {
        this.fightStartDate = fightStartDate;
    }
}
