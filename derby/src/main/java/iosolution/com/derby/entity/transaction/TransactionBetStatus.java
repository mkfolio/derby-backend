package iosolution.com.derby.entity.transaction;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "tbl_transaction_bet_status")
@Getter
@Setter
public class TransactionBetStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int transactionBetStatusId;

    private String transactionBetStatusName;

    @OneToMany(targetEntity = Transaction.class, mappedBy = "transactionBetStatusId", cascade = CascadeType.ALL)
    @JsonManagedReference("transaction-transactionBetStatus")
    private List<Transaction> transactions;
}
