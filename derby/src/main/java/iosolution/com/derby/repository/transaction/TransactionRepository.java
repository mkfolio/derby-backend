package iosolution.com.derby.repository.transaction;

import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.Fights;
import iosolution.com.derby.entity.transaction.Transaction;
import iosolution.com.derby.entity.transaction.TransactionTypeBet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    List<Transaction> findAllByEventIdAndFightNumber(Events eventId, int fightNumber);
    Transaction findByTransactionId(int transactionId);

    @Async
    CompletableFuture<Boolean> existsByTransactionId(int transactionId);

}
