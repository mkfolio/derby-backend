package iosolution.com.derby.repository.reporting;

import iosolution.com.derby.entity.reporting.TellerTransactions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TellerTransactionsRepository extends JpaRepository<TellerTransactions, Integer> {
    List<TellerTransactions> findAllByEventIdOrderByIdDesc(int eventId);
    void deleteByEventId(int eventId);
    TellerTransactions findByTransactionId(int transactionId);
    //List<TellerTransactions> findAllOrderByIdDesc();
}
