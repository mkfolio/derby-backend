package iosolution.com.derby.repository;

import iosolution.com.derby.entity.TellerCashOnHand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TellerCashOnHandRepository extends JpaRepository<TellerCashOnHand, Integer> {
}
