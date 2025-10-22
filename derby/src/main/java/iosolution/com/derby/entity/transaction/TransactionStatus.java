package iosolution.com.derby.entity.transaction;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "tbl_transaction_status")
@Getter
@Setter
public class TransactionStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int transactionStatusId;

    private String transactionStatusName;

    @OneToMany(targetEntity = Transaction.class, mappedBy = "transactionStatusId", cascade = CascadeType.ALL)
    @JsonManagedReference("transaction-transactionStatus")
    private List<Transaction> transactions;

}
