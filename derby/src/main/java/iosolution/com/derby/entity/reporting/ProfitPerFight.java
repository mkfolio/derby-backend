package iosolution.com.derby.entity.reporting;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "tbl_profit_per_fight")
@Getter
@Setter
public class ProfitPerFight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int Id;

    private int eventId;

    private BigDecimal profit;

    private BigDecimal plasada;

    private BigDecimal winnersProfit;

    private BigDecimal totalBets;

    private int fightNumber;

}
