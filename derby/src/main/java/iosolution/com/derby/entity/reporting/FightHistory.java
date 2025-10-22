package iosolution.com.derby.entity.reporting;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tbl_fight_history")
@Getter
@Setter
public class FightHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int Id;

    private int eventId;

    private int fightNumber;

    private String winner;
}
