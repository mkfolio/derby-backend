package iosolution.com.derby.controller;

import iosolution.com.derby.dto.MobileTransactionDTO;
import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.transaction.Transaction;
import iosolution.com.derby.service.MobileTransactionServices;
import iosolution.com.derby.service.TransactionServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/mobile/transactions")
public class MobileTransactionController {

    @Autowired
    private MobileTransactionServices mobileTransactionServices;

    @Autowired
    private TransactionServices transactionServices;

    @Secured("TELLER")
    @PostMapping("/cashIn/{mobileUserId}")
    public void cashInTransaction(@PathVariable int mobileUserId, @RequestBody MobileTransactionDTO mobileTransactionDTO){
        mobileTransactionServices.cashInTransaction(mobileUserId, mobileTransactionDTO.getTransactionId() , mobileTransactionDTO.getAmount());
    }

    @Secured("TELLER")
    @PostMapping("/cashOut/{mobileUserId}")
    public void cashOutTransaction(@PathVariable int mobileUserId, @RequestBody MobileTransactionDTO mobileTransactionDTO){
        mobileTransactionServices.cashOutTransaction(mobileUserId, mobileTransactionDTO.getTransactionId() ,mobileTransactionDTO.getAmount());

    }

    @Secured({"TELLER", "ROLE_MOBILE_USER"})
    @GetMapping("/{id}/wallet")
    public BigDecimal getWalletAmount(@PathVariable int id) {
        return mobileTransactionServices.getMobileWalletAmountById(id);
    }

    @GetMapping("/checkBalance")
    public ResponseEntity<Boolean> checkBalance(@RequestParam("userId") int userId, @RequestParam("amount") BigDecimal amount) {
        boolean hasSufficientBalance = mobileTransactionServices.hasSufficientBalance(userId, amount);
        return ResponseEntity.ok(hasSufficientBalance);
    }

    @PostMapping("/new/{eventId}/{fightNumber}/{BetType}")
    public ResponseEntity<Void> newMobileBetTransaction(@PathVariable Events eventId, @PathVariable int fightNumber, @PathVariable int BetType, @RequestBody Transaction transaction){
        BigDecimal amount = transaction.getTransactionAmount();
        transactionServices.MobileTransaction(eventId,fightNumber,BetType, amount ,transaction);

        return ResponseEntity.ok().build();
    }

}
