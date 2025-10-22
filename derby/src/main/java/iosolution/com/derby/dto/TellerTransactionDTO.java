package iosolution.com.derby.dto;

import java.math.BigDecimal;

public class TellerTransactionDTO {

    private BigDecimal amount;
    private int eventId;
    private int fightNumber;
    private String tellerName;
    private int transactionId;
    private int userId;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public int getFightNumber() {
        return fightNumber;
    }

    public void setFightNumber(int fightNumber) {
        this.fightNumber = fightNumber;
    }

    public String getTellerName() {
        return tellerName;
    }

    public void setTellerName(String tellerName) {
        this.tellerName = tellerName;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
