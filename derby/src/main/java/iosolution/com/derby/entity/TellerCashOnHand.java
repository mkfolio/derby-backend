package iosolution.com.derby.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "tbl_teller_cash_on_hand")
@Setter
@Getter
public class TellerCashOnHand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int userId;

    private BigDecimal cashOnHand;

}
