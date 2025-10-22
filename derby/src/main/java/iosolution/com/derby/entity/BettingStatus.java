package iosolution.com.derby.entity;


import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "tbl_betting_status")
@Getter
@Setter
public class BettingStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int bettingStatusId;

    private String bettingStatusName;

    @OneToMany(targetEntity = Fights.class, mappedBy = "bettingStatusId", cascade = CascadeType.ALL)
    @JsonManagedReference("fight-bet-status")
    private List<Fights> fights;

}
