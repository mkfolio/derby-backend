package iosolution.com.derby.entity.reporting;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CurrentTimestamp;

import java.util.Date;

@Entity
@Table(name = "tbl_mobile_transaction_history")
@Getter
@Setter
public class MobileTransactionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int mobileUsersId;

    private int transactionId;

    private Date createdAt;

    private String transaction;

}
