package iosolution.com.derby.service;

import iosolution.com.derby.entity.BtnTransactionStatus;
import iosolution.com.derby.repository.BtnTransactionStatusRepository;
import iosolution.com.derby.service.reporting.WebSocketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class BtnTransactionStatusService {

    @Autowired
    private BtnTransactionStatusRepository btnTransactionStatusRepository;

    @Autowired
    private WebSocketService webSocketService;

    public void updateBtntransactionStatus(int btnId, boolean isDisable){
        BtnTransactionStatus btnTransactionStatus = btnTransactionStatusRepository.findById(btnId).orElseThrow();
        btnTransactionStatus.setBtnIsDisable(isDisable);
        btnTransactionStatusRepository.save(btnTransactionStatus);
        webSocketService.changeBtnTransactionStatus();
    }

    public boolean checkMeronTransactionIfIsDisable(){
        Optional<BtnTransactionStatus> btnTransactionStatus = btnTransactionStatusRepository.findById(1);
        return btnTransactionStatus.map(BtnTransactionStatus::isBtnIsDisable).orElse(false);
    }

    public boolean checkWalaTransactionIfIsDisable(){
        Optional<BtnTransactionStatus> btnTransactionStatus = btnTransactionStatusRepository.findById(2);
        return btnTransactionStatus.map(BtnTransactionStatus::isBtnIsDisable).orElse(false);
    }

}
