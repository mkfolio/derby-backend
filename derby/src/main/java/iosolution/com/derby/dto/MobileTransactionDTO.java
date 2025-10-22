package iosolution.com.derby.dto;

import java.math.BigDecimal;

public class MobileTransactionDTO {

    private int transactionId;
    private BigDecimal amount;

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
