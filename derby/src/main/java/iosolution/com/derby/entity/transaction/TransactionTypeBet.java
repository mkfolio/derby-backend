package iosolution.com.derby.entity.transaction;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "tbl_transaction_type_bet")
@Getter
@Setter
public class TransactionTypeBet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int transactionTypeBetId;

    private String transactionTypeBetName;

    @OneToMany(targetEntity = Transaction.class, mappedBy = "transactionTypeBetId", cascade = CascadeType.ALL)
    @JsonManagedReference("transaction-transactionTypeBet")
    private List<Transaction> transactions;

}
