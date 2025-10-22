package iosolution.com.derby.entity.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CurrentTimestamp;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "mobile_users")
@Getter
@Setter
public class MobileUsers {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int mobileUsersId;

    private String mobileUsername;

    private String mobilePassword;

    private String mobileName;

    private BigDecimal mobileWalletAmount;

    private Date mobileRegisteredAt;


}
