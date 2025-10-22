package iosolution.com.derby.dto;

import java.math.BigDecimal;
import java.util.Date;

public class TransactionDTO {
    private int id;
    private int eventId;
    private String eventName;
    private int fightNumber;
    private int transactionId;
    private BigDecimal transactionAmount;
    private BigDecimal transactionWonAmount;
    private Date transactionCreatedAt;
    private Date transactionClaimedAt;
    private String transactionTypeName;
    private String transactionTypeBetName;
    private String transactionBetStatusName;
    private String transactionStatus;

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public int getFightNumber() {
        return fightNumber;
    }

    public void setFightNumber(int fightNumber) {
        this.fightNumber = fightNumber;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public BigDecimal getTransactionAmount() {
        return transactionAmount;
    }

    public void setTransactionAmount(BigDecimal transactionAmount) {
        this.transactionAmount = transactionAmount;
    }

    public BigDecimal getTransactionWonAmount() {
        return transactionWonAmount;
    }

    public void setTransactionWonAmount(BigDecimal transactionWonAmount) {
        this.transactionWonAmount = transactionWonAmount;
    }

    public Date getTransactionCreatedAt() {
        return transactionCreatedAt;
    }

    public void setTransactionCreatedAt(Date transactionCreatedAt) {
        this.transactionCreatedAt = transactionCreatedAt;
    }

    public Date getTransactionClaimedAt() {
        return transactionClaimedAt;
    }

    public void setTransactionClaimedAt(Date transactionClaimedAt) {
        this.transactionClaimedAt = transactionClaimedAt;
    }

    public String getTransactionTypeName() {
        return transactionTypeName;
    }

    public void setTransactionTypeName(String transactionTypeName) {
        this.transactionTypeName = transactionTypeName;
    }

    public String getTransactionTypeBetName() {
        return transactionTypeBetName;
    }

    public void setTransactionTypeBetName(String transactionTypeBetName) {
        this.transactionTypeBetName = transactionTypeBetName;
    }

    public String getTransactionBetStatusName() {
        return transactionBetStatusName;
    }

    public void setTransactionBetStatusName(String transactionBetStatusName) {
        this.transactionBetStatusName = transactionBetStatusName;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }
}
