package iosolution.com.derby.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import iosolution.com.derby.entity.transaction.Transaction;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CurrentTimestamp;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "tbl_events")
@Getter
@Setter
public class Events {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int eventId;

    private String eventName;

    private Date eventSchedule;

    private int eventNumberOfFights;

    @ManyToOne
    @JoinColumn(name = "statusId")
    @JsonBackReference("events-status")
    private Status statusId;

    public String getEventStatusName(){
        return statusId != null ? statusId.getStatusName() : null;
    }

    @CurrentTimestamp
    private Date eventRegistered;

    @OneToMany(targetEntity = Fights.class, mappedBy = "eventId", cascade = CascadeType.ALL)
    @JsonManagedReference("event-fight")
    public List<Fights> fights;

    @OneToMany(targetEntity = Transaction.class, mappedBy = "eventId", cascade = CascadeType.ALL)
    @JsonManagedReference("transaction-events")
    public List<Transaction> transactions;

    public Events() {
    }

    public Events(int eventId, String eventName, Date eventSchedule, int eventNumberOfFights, Date eventRegistered, List<Fights> fights) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventSchedule = eventSchedule;
        this.eventNumberOfFights = eventNumberOfFights;
        this.eventRegistered = eventRegistered;
        this.fights = fights;
    }
}
