package iosolution.com.derby.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "tbl_status")
@Getter
@Setter
public class Status {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int statusId;

    private String statusName;

    @OneToMany(targetEntity = Events.class, mappedBy = "statusId", cascade = CascadeType.ALL)
    @JsonManagedReference("events-status")
    private List<Events> events;

    @OneToMany(targetEntity = Fights.class, mappedBy = "statusId", cascade = CascadeType.ALL)
    @JsonManagedReference("fight-status")
    private List<Fights> fights;

}
