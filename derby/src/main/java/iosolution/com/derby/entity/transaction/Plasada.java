package iosolution.com.derby.entity.transaction;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "tbl_plasada")
@Getter
@Setter
public class Plasada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int plasadaId;

    private BigDecimal plasadaAmount;

}
