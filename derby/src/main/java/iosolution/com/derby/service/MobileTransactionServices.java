package iosolution.com.derby.service;

import iosolution.com.derby.entity.reporting.MobileTransactionHistory;
import iosolution.com.derby.entity.user.MobileUsers;
import iosolution.com.derby.repository.MobileTransactionHistoryRepository;
import iosolution.com.derby.repository.user.MobileUsersRepository;
import iosolution.com.derby.websocket.MyWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;


@Service
public class MobileTransactionServices {

    @Autowired
    private MobileUsersRepository mobileUsersRepository;

    @Autowired
    private MobileTransactionHistoryRepository mobileTransactionHistoryRepository;

    @Autowired
    private TransactionServices transactionServices;

    @Autowired
    private MyWebSocketHandler myWebSocketHandler;

    public void cashInTransaction(int mobileUserId, int transactionId, BigDecimal amount){

        MobileUsers mobileUsers = mobileUsersRepository.findById(mobileUserId).orElseThrow();

        mobileUsers.setMobileWalletAmount(mobileUsers.getMobileWalletAmount().add(amount));

        MobileTransactionHistory mobileTransactionHistory = new MobileTransactionHistory();
        mobileTransactionHistory.setMobileUsersId(mobileUserId);
        mobileTransactionHistory.setCreatedAt(new Date(System.currentTimeMillis()));
        mobileTransactionHistory.setTransactionId(transactionId);
        mobileTransactionHistory.setTransaction("CASH IN Amount of : " + amount);

        mobileUsersRepository.save(mobileUsers);
        mobileTransactionHistoryRepository.save(mobileTransactionHistory);
        myWebSocketHandler.sendMessageToUser(mobileUserId, "CASH IN");
    }

    public void cashOutTransaction(int mobileUserId, int transactionId ,BigDecimal amount){

        MobileUsers mobileUsers = mobileUsersRepository.findById(mobileUserId).orElseThrow();

        MobileTransactionHistory mobileTransactionHistory = new MobileTransactionHistory();

        mobileTransactionHistory.setMobileUsersId(mobileUserId);
        mobileTransactionHistory.setCreatedAt(new Date(System.currentTimeMillis()));
        mobileTransactionHistory.setTransactionId(transactionId);
        mobileTransactionHistory.setTransaction("CASH OUT Amount of : " + amount);

        mobileUsers.setMobileWalletAmount(mobileUsers.getMobileWalletAmount().subtract(amount));
        mobileUsersRepository.save(mobileUsers);
        mobileTransactionHistoryRepository.save(mobileTransactionHistory);
        myWebSocketHandler.sendMessageToUser(mobileUserId, "CASH IN");

    }

    public BigDecimal getMobileWalletAmountById(int mobileUsersId) {
        return mobileUsersRepository.findById(mobileUsersId)
                .map(MobileUsers::getMobileWalletAmount)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + mobileUsersId));
    }

    public boolean hasSufficientBalance(int mobileUserId, BigDecimal amount) {
        MobileUsers mobileUsers = mobileUsersRepository.findById(mobileUserId).orElseThrow();

        BigDecimal balance = mobileUsers.getMobileWalletAmount();

        return balance.compareTo(amount) >= 0;
    }

    public Page<MobileTransactionHistory> getAllTransactionByMobileUserId(int mobileUserId, Pageable pageable){
        //Pageable pageable1 = PageRequest.of(pageable, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return mobileTransactionHistoryRepository.findAllByMobileUsersIdOrderByIdDesc(mobileUserId, pageable);
    }






}
