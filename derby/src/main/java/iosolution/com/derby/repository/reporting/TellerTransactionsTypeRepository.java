package iosolution.com.derby.repository.reporting;

import iosolution.com.derby.entity.reporting.TellerTransactionsType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TellerTransactionsTypeRepository extends JpaRepository<TellerTransactionsType, Integer> {
}
