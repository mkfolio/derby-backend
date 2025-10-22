package iosolution.com.derby.controller.reporting;

import iosolution.com.derby.dto.TellerTransactionDTO;
import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.reporting.TellerTransactions;
import iosolution.com.derby.entity.reporting.TellerTransactionsType;
import iosolution.com.derby.repository.reporting.TellerTransactionsTypeRepository;
import iosolution.com.derby.service.TransactionServices;
import iosolution.com.derby.service.reporting.TellerTransactionsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tellerTransactions")
public class TellerTransactionsController {

    @Autowired
    private TellerTransactionsService tellerTransactionsService;

    @Autowired
    private TransactionServices transactionServices;

    @Autowired
    private TellerTransactionsTypeRepository tellerTransactionsTypeRepository;

    @GetMapping
    public List<TellerTransactions> getAll(){
        return tellerTransactionsService.findAll();
    }

    @GetMapping("/{eventId}")
    public List<TellerTransactions> findByEventId(@PathVariable int eventId){
        return tellerTransactionsService.findByEventId(eventId);
    }

    @GetMapping("/byTransactionId/{transactionId}")
    public TellerTransactions findByTransactionId(@PathVariable int transactionId){
        return tellerTransactionsService.findByTransactionId(transactionId);
    }

    @PostMapping("/generateTellerTransaction/{eventId}")
    public void generateNewTellerTransaction(@PathVariable int eventId, @RequestBody TellerTransactionDTO tellerTransactions ){

        TellerTransactionsType tellerTransactionsType = tellerTransactionsTypeRepository.findById(2).orElseThrow();
        transactionServices.generateTellerTransaction(eventId,
                tellerTransactions.getUserId(),
                tellerTransactions.getTellerName(),
                tellerTransactions.getAmount(),
                tellerTransactions.getFightNumber(),
                tellerTransactions.getTransactionId(),
                tellerTransactionsType);
    }
}
