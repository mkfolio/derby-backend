package iosolution.com.derby.controller;

import iosolution.com.derby.service.BtnTransactionStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/btnTransactionStatus")
public class BtnTransactionStatusController {

    @Autowired
    private BtnTransactionStatusService btnTransactionStatusService;

    @PostMapping("/{btnId}")
    public void updateBtntransactionStatus(@PathVariable int btnId, @RequestParam("isDisable") boolean isDisable) {
        btnTransactionStatusService.updateBtntransactionStatus(btnId, isDisable);
    }

    @GetMapping("/meronIsDisabled")
    public ResponseEntity<Boolean> checkMeronTransactionIfIsDisable(){
        boolean isDisabled = btnTransactionStatusService.checkMeronTransactionIfIsDisable();
        return ResponseEntity.ok(isDisabled);
    }

    @GetMapping("/walaIsDisabled")
    public ResponseEntity<Boolean> checkWalaTransactionIfIsDisable(){
        boolean isDisabled = btnTransactionStatusService.checkWalaTransactionIfIsDisable();
        return ResponseEntity.ok(isDisabled);
    }

}
