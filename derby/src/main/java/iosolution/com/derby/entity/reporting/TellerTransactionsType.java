package iosolution.com.derby.entity.reporting;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import iosolution.com.derby.entity.user.Users;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "tbl_teller_transaction_type")
@Getter
@Setter
public class TellerTransactionsType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int transactionTypeId;

    private String transactionTypeName;

    @OneToMany(targetEntity = TellerTransactions.class, mappedBy = "transactionTypeId")
    @JsonManagedReference("tellerTransaction-tellerTransactionType")
    private List<TellerTransactions> tellerTransactions;

}
