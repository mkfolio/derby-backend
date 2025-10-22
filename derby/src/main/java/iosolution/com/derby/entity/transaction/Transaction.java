package iosolution.com.derby.entity.transaction;

import com.fasterxml.jackson.annotation.JsonBackReference;
import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.Fights;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CurrentTimestamp;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "tbl_transaction")
@Getter
@Setter
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "eventId")
    @JsonBackReference("transaction-events")
    private Events eventId;

    private int fightNumber;

    private int mobileUserId;

    @Column(unique = true)
    private int transactionId;

    private BigDecimal transactionAmount;

    private BigDecimal transactionWonAmount;

    private Date transactionCreatedAt;

    @ManyToOne
    @JoinColumn(name = "transactionTypeId")
    @JsonBackReference("transaction-transactionType")
    private TransactionType transactionTypeId;

    public String getTransactionTypeName(){
        return transactionTypeId != null ? transactionTypeId.getTransactionTypeName() : null;
    }

    @ManyToOne
    @JoinColumn(name = "transactionTypeBetId")
    @JsonBackReference("transaction-transactionTypeBet")
    private TransactionTypeBet transactionTypeBetId;

    public String getTransactionTypeBetName(){
        return transactionTypeBetId != null ? transactionTypeBetId.getTransactionTypeBetName() : null;
    }

    @ManyToOne
    @JoinColumn(name = "transactionBetStatusId")
    @JsonBackReference("transaction-transactionBetStatus")
    private TransactionBetStatus transactionBetStatusId;

    public String getTransactionBetStatusName(){
        return transactionBetStatusId != null ? transactionBetStatusId.getTransactionBetStatusName() : null;
    }

    @ManyToOne
    @JoinColumn(name = "transactionStatusId")
    @JsonBackReference("transaction-transactionStatus")
    private TransactionStatus transactionStatusId;

    public String getTransactionStatus(){
        return transactionStatusId != null ? transactionStatusId.getTransactionStatusName() : null;
    }

    private Date transactionClaimedAt;

    private String transactionComment;

}
