package iosolution.com.derby.service;

import iosolution.com.derby.controller.websocket.WebSocketController;
import iosolution.com.derby.dto.TransactionDTO;
import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.Fights;
import iosolution.com.derby.entity.reporting.MobileTransactionHistory;
import iosolution.com.derby.entity.reporting.TellerTransactions;
import iosolution.com.derby.entity.reporting.TellerTransactionsType;
import iosolution.com.derby.entity.transaction.*;
import iosolution.com.derby.entity.user.MobileUsers;
import iosolution.com.derby.entity.user.Users;
import iosolution.com.derby.repository.BettingStatusRepository;
import iosolution.com.derby.repository.EventsRepository;
import iosolution.com.derby.repository.FightsRepository;
import iosolution.com.derby.repository.MobileTransactionHistoryRepository;
import iosolution.com.derby.repository.reporting.TellerTransactionsRepository;
import iosolution.com.derby.repository.reporting.TellerTransactionsTypeRepository;
import iosolution.com.derby.repository.transaction.*;
import iosolution.com.derby.repository.user.MobileUsersRepository;
import iosolution.com.derby.repository.user.UsersRepository;
import iosolution.com.derby.service.reporting.WebSocketService;
import iosolution.com.derby.websocket.MyWebSocketHandler;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

@Service
public class TransactionServices {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private FightsRepository fightsRepository;

    @Autowired
    private BettingStatusRepository bettingStatusRepository;

    @Autowired
    private EventsRepository eventsRepository;

    @Autowired
    private TransactionBetStatusRepository transactionBetStatusRepository;

    @Autowired
    private TransactionStatusRepository transactionStatusRepository;

    @Autowired
    private TransactionTypeBetRepository transactionTypeBetRepository;

    @Autowired
    private TransactionTypeRepository transactionTypeRepository;

    @Autowired
    private PlasadaRepository plasadaRepository;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private FightsServices fightsServices;

    @Autowired
    private MobileUsersRepository mobileUsersRepository;

    @Autowired
    private MyWebSocketHandler myWebSocketHandler;

    @Autowired
    private MobileTransactionHistoryRepository mobileTransactionHistoryRepository;

    @Autowired
    private PayoutCalculationService payoutCalculationService;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private TellerTransactionsRepository tellerTransactionsRepository;

    @Autowired
    private TellerTransactionsTypeRepository tellerTransactionsTypeRepository;

    @Autowired
    private WebSocketController webSocketController;

    @Transactional
    public void TicketTransaction(Events eventId, int fightNumber,int BetType, int userId , BigDecimal amount, Transaction transaction){

        Fights fight = fightsRepository.findAllByEventIdAndFightNumber(eventId,fightNumber);
        Users users = usersRepository.findById(userId).orElseThrow();
        TellerTransactionsType tellerTransactionsType = tellerTransactionsTypeRepository.findById(1).orElseThrow();

        TransactionBetStatus transactionBetStatus = transactionBetStatusRepository.findById(1).orElseThrow();
        TransactionStatus transactionStatus = transactionStatusRepository.findById(1).orElseThrow();
        TransactionTypeBet transactionTypeBet = transactionTypeBetRepository.findById(BetType).orElseThrow();
        TransactionType transactionType = transactionTypeRepository.findById(1).orElseThrow();
        Date now = new Date(System.currentTimeMillis());

        transaction.setEventId(eventId);
        transaction.setFightNumber(fight.getFightNumber());
        transaction.setTransactionCreatedAt(now);
        transaction.setTransactionBetStatusId(transactionBetStatus);
        transaction.setTransactionStatusId(transactionStatus);
        transaction.setTransactionTypeBetId(transactionTypeBet);
        transaction.setTransactionTypeId(transactionType);

        if(BetType == 1) {
            fight.setFightMeronAmount(fight.getFightMeronAmount().add(amount));
            fightsRepository.save(fight);
        } else {
            fight.setFightWalaAmount(fight.getFightWalaAmount().add(amount));
            fightsRepository.save(fight);
        }

        payoutCalculationService.calculatePayout(fight);
        transactionRepository.save(transaction);
        int _eventId = eventId.getEventId();
        generateTellerTransaction(_eventId, userId,users.getName(), amount, fightNumber, transaction.getTransactionId(), tellerTransactionsType);

        webSocketController.declareStatusMonitor();

    }

    @Transactional
    public void MobileTransaction(Events eventId, int fightNumber, int BetType, BigDecimal amount, Transaction transaction) {
        Fights fight = fightsRepository.findAllByEventIdAndFightNumber(eventId, fightNumber);

        TransactionBetStatus transactionBetStatus = transactionBetStatusRepository.findById(1).orElseThrow();
        TransactionStatus transactionStatus = transactionStatusRepository.findById(1).orElseThrow();
        TransactionTypeBet transactionTypeBet = transactionTypeBetRepository.findById(BetType).orElseThrow();
        TransactionType transactionType = transactionTypeRepository.findById(2).orElseThrow();
        MobileUsers mobileUsers = mobileUsersRepository.findById(transaction.getMobileUserId()).orElseThrow();

        Date now = new Date(System.currentTimeMillis());

        transaction.setEventId(eventId);
        transaction.setFightNumber(fight.getFightNumber());
        transaction.setTransactionCreatedAt(now);
        transaction.setTransactionBetStatusId(transactionBetStatus);
        transaction.setTransactionStatusId(transactionStatus);
        transaction.setTransactionTypeBetId(transactionTypeBet);
        transaction.setTransactionTypeId(transactionType);
        transactionRepository.save(transaction);

        // Update MobileUsers wallet amount
        mobileUsers.setMobileWalletAmount(mobileUsers.getMobileWalletAmount().subtract(amount));

        if (BetType == 1) {
            fight.setFightMeronAmount(fight.getFightMeronAmount().add(amount));
        } else {
            fight.setFightWalaAmount(fight.getFightWalaAmount().add(amount));
        }

        payoutCalculationService.calculatePayout(fight);

        MobileTransactionHistory mobileTransactionHistory = getMobileTransactionHistory(transaction, now, transactionTypeBet);

        // Batch save operations
        mobileUsersRepository.save(mobileUsers);
        //fightsRepository.save(fight);
        mobileTransactionHistoryRepository.save(mobileTransactionHistory);

        // Trigger WebSocket notification
        webSocketController.declareStatusMonitor();
    }

    private static MobileTransactionHistory getMobileTransactionHistory(Transaction transaction, Date now, TransactionTypeBet transactionTypeBet) {

        MobileTransactionHistory mobileTransactionHistory = new MobileTransactionHistory();
        mobileTransactionHistory.setMobileUsersId(transaction.getMobileUserId());
        mobileTransactionHistory.setTransactionId(transaction.getTransactionId());
        mobileTransactionHistory.setCreatedAt(now);
        mobileTransactionHistory.setTransaction("Bet To : " + transactionTypeBet.getTransactionTypeBetName() +
                " Amount Of " + transaction.getTransactionAmount() +
                " / Date : " + transaction.getTransactionCreatedAt());

        return mobileTransactionHistory;
    }

    public Transaction getByTransactionId(int transactionId){
        return transactionRepository.findByTransactionId(transactionId);
    }

    public TransactionDTO getTransactionByTransactionId(int transactionId) {
        Transaction transaction = transactionRepository.findByTransactionId(transactionId);
        if (transaction == null) {
            throw new EntityNotFoundException("Transaction not found with transactionId: " + transactionId);
        }
        return convertToDto(transaction);
    }

    private TransactionDTO convertToDto(Transaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());

        Events event = transaction.getEventId();
        if (event != null) {
            dto.setEventId(event.getEventId());
            dto.setEventName(event.getEventName());
        }

//        dto.setEventId(transaction.getEventId());
//        dto.setEventName(transaction.getEventId().getEventName()); // Set event name
        dto.setFightNumber(transaction.getFightNumber());
        dto.setTransactionId(transaction.getTransactionId());
        dto.setTransactionAmount(transaction.getTransactionAmount());
        dto.setTransactionWonAmount(transaction.getTransactionWonAmount());
        dto.setTransactionCreatedAt(transaction.getTransactionCreatedAt());
        dto.setTransactionClaimedAt(transaction.getTransactionClaimedAt());
        dto.setTransactionTypeName(transaction.getTransactionTypeName());
        dto.setTransactionTypeBetName(transaction.getTransactionTypeBetName());
        dto.setTransactionBetStatusName(transaction.getTransactionBetStatusName());
        dto.setTransactionStatus(transaction.getTransactionStatus());
        return dto;
    }

    public void setTransactionStatus(int transactionId){
        Transaction _transaction = transactionRepository.findByTransactionId(transactionId);
        TransactionStatus transactionStatus = transactionStatusRepository.findById(4).orElseThrow();

        _transaction.setTransactionStatusId(transactionStatus);
        _transaction.setTransactionClaimedAt(new Date(System.currentTimeMillis()));

        transactionRepository.save(_transaction);

        //generateTellerTransaction();
    }

    @Async
    public CompletableFuture<Boolean> checkTransactionId(int transactionId) {
        return transactionRepository.existsByTransactionId(transactionId);
    }

    public void generateTellerTransaction(int eventId,int userId, String name, BigDecimal amount, int fightNumber, int transactionId, TellerTransactionsType transactionTypeId){

        TellerTransactions tellerTransactions = new TellerTransactions();

        tellerTransactions.setTransactionId(transactionId);
        tellerTransactions.setTellerName(name);
        tellerTransactions.setEventId(eventId);
        tellerTransactions.setUserId(userId);
        tellerTransactions.setTransactionTypeId(transactionTypeId);
        tellerTransactions.setAmount(amount);
        tellerTransactions.setFightNumber(fightNumber);
        tellerTransactions.setTransactDateTime(new Date(System.currentTimeMillis()));

        tellerTransactionsRepository.save(tellerTransactions);
    }



}
