package iosolution.com.derby.entity.user;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CurrentTimestamp;

import java.util.Date;

@Entity
@Table(name = "users")
@Getter
@Setter
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int userId;

    private String username;

    private String password;

    private boolean isActive;

    private String name;

    private Date registrationDate;

    @ManyToOne
    @JoinColumn(name = "userTypeId", referencedColumnName = "userTypeId")
    @JsonBackReference("user-userType")
    private UsersType userTypeId;


}
