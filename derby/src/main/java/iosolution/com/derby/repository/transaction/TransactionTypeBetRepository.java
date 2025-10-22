package iosolution.com.derby.repository.transaction;

import iosolution.com.derby.entity.transaction.TransactionTypeBet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionTypeBetRepository extends JpaRepository<TransactionTypeBet, Integer> {
}
