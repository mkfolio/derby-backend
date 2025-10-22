package iosolution.com.derby.entity.reporting;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "tbl_event_total_amounts")
@Getter
@Setter
public class EventTotalAmounts {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int Id;

    private int eventId;

    private BigDecimal totalPlasada;

    private BigDecimal totalBetAmounts;

    private BigDecimal totalForWinnerAmounts;

}
