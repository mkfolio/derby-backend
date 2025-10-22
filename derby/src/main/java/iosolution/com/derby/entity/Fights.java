package iosolution.com.derby.entity;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import iosolution.com.derby.entity.transaction.Transaction;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "tbl_fights")
@Getter
@Setter
@ToString
public class Fights {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int fightId;

    private int fightNumber;

    @ManyToOne
    @JoinColumn(name = "eventId")
    @JsonBackReference("event-fight")
    private Events eventId;

    private boolean fightIsRedeclare;

    private BigDecimal currentPlasada;

    private BigDecimal fightMeronAmount;

    private BigDecimal fightMeronPayout;

    private BigDecimal fightWalaAmount;

    private BigDecimal fightWalaPayout;

    @ManyToOne
    @JoinColumn(name = "bettingStatusId")
    @JsonBackReference("fight-bet-status")
    private BettingStatus bettingStatusId;

    public String getBettingStatusName() {
        return bettingStatusId != null ? bettingStatusId.getBettingStatusName() : null;
    }

    @ManyToOne
    @JoinColumn(name = "statusId")
    @JsonBackReference("fight-status")
    private Status statusId;

    public String getFightStatusName() {
        return statusId != null ? statusId.getStatusName() : null;
    }

    private String fightWinner;

    private Date fightStartDate;

//    @OneToMany(targetEntity = Transaction.class, mappedBy = "fightNumber", cascade = CascadeType.ALL)
//    @JsonManagedReference("transaction-fights")
//    private List<Transaction> transactions;

    public Fights() {
    }

    public Fights(int fightId, int fightNumber, Events eventId, BigDecimal fightMeronAmount, BigDecimal fightMeronPayout, BigDecimal fightWalaAmount, BigDecimal fightWalaPayout, BettingStatus bettingStatusId, Status statusId, String fightWinner) {
        this.fightId = fightId;
        this.fightNumber = fightNumber;
        this.eventId = eventId;
        this.fightMeronAmount = fightMeronAmount;
        this.fightMeronPayout = fightMeronPayout;
        this.fightWalaAmount = fightWalaAmount;
        this.fightWalaPayout = fightWalaPayout;
        this.bettingStatusId = bettingStatusId;
        this.statusId = statusId;
        this.fightWinner = fightWinner;
    }
}
