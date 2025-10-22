package iosolution.com.derby.entity.transaction;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "tbl_transaction_type")
@Getter
@Setter
public class TransactionType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int transactionTypeId;

    private String transactionTypeName;

    @OneToMany(targetEntity = Transaction.class, mappedBy = "transactionTypeId", cascade = CascadeType.ALL)
    @JsonManagedReference("transaction-transactionType")
    private List<Transaction> transactions;

}
