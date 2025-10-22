package iosolution.com.derby.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tbl_btn_transaction_status")
@Getter
@Setter
public class BtnTransactionStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int btnId;

    private String btnName;

    private boolean btnIsDisable;

}
