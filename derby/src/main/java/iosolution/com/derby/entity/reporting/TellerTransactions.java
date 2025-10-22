package iosolution.com.derby.entity.reporting;

import com.fasterxml.jackson.annotation.JsonBackReference;
import iosolution.com.derby.entity.transaction.TransactionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "tbl_teller_transactions")
@Getter
@Setter
public class TellerTransactions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int Id;

    private String tellerName;

    private int userId;

    private int eventId;

    private int transactionId;

    private int fightNumber;

    private Date transactDateTime;

    @ManyToOne
    @JoinColumn(name = "transactionTypeId", referencedColumnName = "transactionTypeId")
    @JsonBackReference("tellerTransaction-tellerTransactionType")
    private TellerTransactionsType transactionTypeId;

    public String getTransactionTypeName(){
        return transactionTypeId != null ? transactionTypeId.getTransactionTypeName() : null;
    }

    private BigDecimal amount;

}
