package iosolution.com.derby.repository.transaction;

import iosolution.com.derby.entity.transaction.Plasada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlasadaRepository extends JpaRepository<Plasada, Integer> {
}
