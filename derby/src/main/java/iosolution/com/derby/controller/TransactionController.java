package iosolution.com.derby.controller;

import iosolution.com.derby.dto.TransactionDTO;
import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.Fights;
import iosolution.com.derby.entity.transaction.Transaction;
import iosolution.com.derby.service.TransactionServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionServices transactionServices;

    @Secured("TELLER")
    @PostMapping("/new/{eventId}/{fightNumber}/{BetType}/{userId}")
    public void newTicketTransaction(@PathVariable Events eventId, @PathVariable int fightNumber, @PathVariable int BetType, @PathVariable int userId , @RequestBody Transaction transaction){

        BigDecimal amount = transaction.getTransactionAmount();
        transactionServices.TicketTransaction(eventId,fightNumber,BetType, userId, amount ,transaction);
    }

    @Secured("TELLER")
    @GetMapping("/getTransaction/{transactionId}")
    public Transaction getByTransactionId(@PathVariable int transactionId){
        return transactionServices.getByTransactionId(transactionId);
    }

    @GetMapping("/getAllDetails/{transactionId}")
    public ResponseEntity<TransactionDTO> getTransactionById(@PathVariable int transactionId) {
        TransactionDTO transaction = transactionServices.getTransactionByTransactionId(transactionId);
        return new ResponseEntity<>(transaction, HttpStatus.OK);
    }

    @Secured("TELLER")
    @PostMapping("/claim/{transactionId}")
    public void setTransactionStatusToClaim(@PathVariable int transactionId){
        transactionServices.setTransactionStatus(transactionId);
    }

    @GetMapping("/check/{transactionId}")
    public CompletableFuture<ResponseEntity<CheckResponseTransactionId>> checkTransactionIdIfExists(@PathVariable int transactionId) {
        return transactionServices.checkTransactionId(transactionId)
                .thenApply(exists -> ResponseEntity.ok(new CheckResponseTransactionId(exists)));
    }
}
