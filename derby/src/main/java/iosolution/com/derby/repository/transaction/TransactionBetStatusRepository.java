package iosolution.com.derby.repository.transaction;

import iosolution.com.derby.entity.transaction.TransactionBetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionBetStatusRepository extends JpaRepository<TransactionBetStatus, Integer> {
}
