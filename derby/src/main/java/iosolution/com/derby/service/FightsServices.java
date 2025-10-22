package iosolution.com.derby.service;

import iosolution.com.derby.controller.websocket.WebSocketController;
import iosolution.com.derby.entity.*;
import iosolution.com.derby.entity.reporting.EventTotalAmounts;
import iosolution.com.derby.entity.reporting.FightHistory;
import iosolution.com.derby.entity.reporting.MobileTransactionHistory;
import iosolution.com.derby.entity.reporting.ProfitPerFight;
import iosolution.com.derby.entity.transaction.*;
import iosolution.com.derby.entity.user.MobileUsers;
import iosolution.com.derby.repository.*;
import iosolution.com.derby.repository.reporting.FightHistoryRepository;
import iosolution.com.derby.repository.reporting.ProfitPerFightRepository;
import iosolution.com.derby.repository.transaction.*;
import iosolution.com.derby.repository.user.MobileUsersRepository;
import iosolution.com.derby.websocket.MyWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class FightsServices {

    @Autowired
    private FightsRepository fightsRepository;

    @Autowired
    private BettingStatusRepository bettingStatusRepository;

    @Autowired
    private EventsRepository eventsRepository;

    @Autowired
    private StatusRepository statusRepository;

    @Autowired
    private FightHistoryRepository fightHistoryRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionTypeBetRepository transactionTypeBetRepository;

    @Autowired
    private TransactionBetStatusRepository transactionBetStatusRepository;

    @Autowired
    private TransactionStatusRepository transactionStatusRepository;

    @Autowired
    private MobileUsersRepository mobileUsersRepository;

    @Autowired
    private MobileTransactionHistoryRepository mobileTransactionHistoryRepository;

    @Autowired
    private MyWebSocketHandler webSocketHandler;

    @Autowired
    private WebSocketController webSocketController;

    @Autowired
    private PayoutCalculationService payoutCalculationService;

    @Autowired
    private EventTotalAmountsRepository eventTotalAmountsRepository;

    @Autowired
    private ProfitPerFightRepository profitPerFightRepository;

    @Autowired
    private PlasadaRepository plasadaRepository;

    private BigDecimal _payOutAmount;

    @Transactional
    public void generateFights(int eventId, int numberOfFights){
        BettingStatus bettingStatus = bettingStatusRepository.findById(3)
                .orElseThrow(() -> new RuntimeException("BettingStatus not found"));

        Events events = eventsRepository.findById(eventId).orElseThrow(() ->
                new RuntimeException("eventID not found"));
        BigDecimal number = BigDecimal.valueOf(0);

        Status statusId = statusRepository.findById(1).orElseThrow();

        // Create a list to hold the Fights entities
        List<Fights> fightsList = new ArrayList<>();

        for (int i = 1; i <= numberOfFights; i++) {
            Fights fights = new Fights();

            fights.setEventId(events);
            fights.setFightIsRedeclare(false);
            fights.setFightNumber(i);
            fights.setBettingStatusId(bettingStatus);
            fights.setFightMeronAmount(number);
            fights.setFightMeronPayout(number);
            fights.setFightWalaAmount(number);
            fights.setFightWalaPayout(number);
            fights.setStatusId(statusId);
            fights.setFightWinner(null);

            fightsList.add(fights);

            if (i % 30 == 0) {
                fightsRepository.saveAll(fightsList);
                fightsRepository.flush();
                fightsList.clear();
            }
        }

        // Save any remaining Fights entities in the list
        if (!fightsList.isEmpty()) {
            fightsRepository.saveAll(fightsList);
        }

    }

    public Fights findAllByEventIdAndFightNumber(Events eventId,int fightNumber){
        return fightsRepository.findAllByEventIdAndFightNumber(eventId, fightNumber);
    }

    public List<Fights> findByEventId(Events fightEventId){
        return fightsRepository.findAllByEventId(fightEventId);
    }

    @Transactional
    public void updateFightStatus(Events eventId, int fightNumber){
            Fights fight = findAllByEventIdAndFightNumber(eventId, fightNumber);
            Status status = statusRepository.findById(2).orElseThrow();
            Plasada plasada = plasadaRepository.findById(1).orElseThrow();
            fight.setCurrentPlasada(plasada.getPlasadaAmount());
            fight.setFightStartDate(new Date(System.currentTimeMillis()));
            fight.setStatusId(status);
            fightsRepository.save(fight);
            webSocketHandler.broadcastMessage(new TextMessage("updateFightStatus"));

    }

    @Transactional
    public void updateFightBetStatus(Events eventId, int fightNumber, String betStatus){

        int _betStatus = 0;

        if(Objects.equals(betStatus, "OPEN BET")){
            _betStatus = 1;
        }
        else if(Objects.equals(betStatus, "CLOSE BET")){
            webSocketController.closeModalTicket();
            _betStatus = 3;
        } else {
            _betStatus = 2;

        }

        Fights fight = findAllByEventIdAndFightNumber(eventId, fightNumber);
        BettingStatus bettingStatus = bettingStatusRepository.findById(_betStatus).orElseThrow();
        fight.setBettingStatusId(bettingStatus);
        fightsRepository.save(fight);
        //webSocketController.updateBetStatus();
        webSocketController.declareStatusMonitor();
        webSocketHandler.broadcastMessage(new TextMessage("updateFightStatus"));

    }

    @Transactional
    public void declareWinner(Events eventId, int fightNumber, String winner) {
        Fights fight = findAllByEventIdAndFightNumber(eventId, fightNumber);
        Status status = statusRepository.findById(4).orElseThrow();
        fight.setStatusId(status);
        fight.setFightWinner(winner);

        if(!Objects.equals(winner, "CANCEL FIGHT"))
        {
            fight.setFightIsRedeclare(true);
        } else {
            fight.setFightIsRedeclare(false);
        }

        fightsRepository.save(fight);

        saveFightHistory(eventId, fightNumber, winner);

        TransactionTypeBet transactionTypeBet = getTransactionTypeBetForWinner(winner);
        BigDecimal payoutMultiplier = getPayoutMultiplierForWinner(fight, winner);

        if(winner.equals("WALA") || winner.equals("MERON")){
            BigDecimal winningAmount = getWinningAmount(fight, winner);
            BigDecimal losingAmount = getLosingAmount(fight, winner);
            computePlasadaAndWinnerAmount(fight, eventId, losingAmount, payoutMultiplier, winningAmount );
        }

        BigDecimal payoutPercentage = payoutMultiplier.divide(BigDecimal.valueOf(100));
        List<Transaction> transactions = transactionRepository.findAllByEventIdAndFightNumber(eventId, fightNumber);

        if (transactions != null && !transactions.isEmpty()) {
            processTransactions(transactions, transactionTypeBet, payoutPercentage, winner);
        }

        webSocketController.activateFightHistory();
        webSocketHandler.broadcastMessage(new TextMessage("updateFightStatus"));
    }

    private void saveFightHistory(Events eventId, int fightNumber, String winner) {
        FightHistory fightHistory = new FightHistory();
        fightHistory.setEventId(eventId.getEventId());
        fightHistory.setFightNumber(fightNumber);
        fightHistory.setWinner(winner);
        fightHistoryRepository.save(fightHistory);
    }

    private TransactionTypeBet getTransactionTypeBetForWinner(String winner) {
        switch (winner) {
            case "MERON":
                return transactionTypeBetRepository.findById(1).orElseThrow();
            case "WALA":
                return transactionTypeBetRepository.findById(2).orElseThrow();
            case "CANCEL FIGHT":
                return transactionTypeBetRepository.findById(3).orElseThrow();
            case "DRAW":
                return transactionTypeBetRepository.findById(4).orElseThrow();
            default:
                return null;
        }
    }

    private BigDecimal getPayoutMultiplierForWinner(Fights fight, String winner) {
        return switch (winner) {
            case "MERON" -> fight.getFightMeronPayout();
            case "WALA" -> fight.getFightWalaPayout();
            default -> BigDecimal.ZERO;
        };
    }

    private void processTransactions(List<Transaction> transactions, TransactionTypeBet transactionTypeBet, BigDecimal payoutPercentage, String winner) {
        TransactionBetStatus winStatus = transactionBetStatusRepository.findById(2).orElseThrow();
        TransactionBetStatus cancelStatus = transactionBetStatusRepository.findById(4).orElseThrow();
        TransactionBetStatus drawStatus = transactionBetStatusRepository.findById(5).orElseThrow();
        TransactionBetStatus loseStatus = transactionBetStatusRepository.findById(3).orElseThrow();
        TransactionStatus unclaimedStatus = transactionStatusRepository.findById(2).orElseThrow();
        TransactionStatus processedStatus = transactionStatusRepository.findById(4).orElseThrow();
        TransactionStatus lostStatus = transactionStatusRepository.findById(3).orElseThrow();

        Map<Integer, MobileUsers> mobileUsersCache = new HashMap<>();
        List<MobileTransactionHistory> mobileTransactionHistories = new ArrayList<>();
        Map<Integer, BigDecimal> totalAmountsByUser = new HashMap<>();

        for (Transaction transaction : transactions) {
            if (Objects.equals(transaction.getTransactionTypeName(), "TICKET")) {
                handleTicketTransaction(transaction, transactionTypeBet, payoutPercentage, winStatus, cancelStatus, drawStatus, loseStatus, unclaimedStatus, winner, lostStatus);
            } else {
                handleMobileTransaction(transaction, transactionTypeBet, payoutPercentage, winStatus, cancelStatus, drawStatus, loseStatus, processedStatus, winner, lostStatus, mobileUsersCache, mobileTransactionHistories);

                // Accumulate total amount for the mobile user
                int mobileUserId = transaction.getMobileUserId();
                BigDecimal transactionAmount = _payOutAmount;
                if (transaction.getTransactionBetStatusId().equals(winStatus) ||
                        transaction.getTransactionBetStatusId().equals(cancelStatus) ||
                        transaction.getTransactionBetStatusId().equals(drawStatus)) {
                    totalAmountsByUser.merge(mobileUserId, transactionAmount, BigDecimal::add);
                }
            }
        }

        transactionRepository.saveAll(transactions); // Batch save all transactions
        mobileUsersRepository.saveAll(mobileUsersCache.values()); // Batch save all updated mobile users
        mobileTransactionHistoryRepository.saveAll(mobileTransactionHistories); // Batch save all mobile transaction histories

        // Send WebSocket message to each user with their total amount
        totalAmountsByUser.forEach((mobileUserId, payOutAmount) -> {
            String message = "Your total transaction amount: " + payOutAmount.toString();
            webSocketHandler.sendMessageToUser(mobileUserId, message);
        });
    }

    private void handleTicketTransaction(Transaction transaction, TransactionTypeBet transactionTypeBet, BigDecimal payoutPercentage, TransactionBetStatus winStatus, TransactionBetStatus cancelStatus, TransactionBetStatus drawStatus, TransactionBetStatus loseStatus, TransactionStatus unclaimedStatus, String winner, TransactionStatus lostStatus) {
        BigDecimal amount = transaction.getTransactionAmount();
        if (transaction.getTransactionTypeBetId().equals(transactionTypeBet)) {
            BigDecimal payOutAmount = amount.multiply(payoutPercentage).setScale(0, RoundingMode.CEILING);
            transaction.setTransactionBetStatusId(winStatus);
            transaction.setTransactionWonAmount(payOutAmount);
            transaction.setTransactionStatusId(unclaimedStatus);

        } else if (Objects.equals(winner, "CANCEL FIGHT")) {
            transaction.setTransactionBetStatusId(cancelStatus);
            transaction.setTransactionWonAmount(amount);
            transaction.setTransactionStatusId(unclaimedStatus);

        } else if (Objects.equals(winner, "DRAW")) {
            transaction.setTransactionBetStatusId(drawStatus);
            transaction.setTransactionWonAmount(amount);
            transaction.setTransactionStatusId(unclaimedStatus);

        } else {
            transaction.setTransactionBetStatusId(loseStatus);
            transaction.setTransactionStatusId(lostStatus);
        }
    }

    private void handleMobileTransaction(Transaction transaction, TransactionTypeBet transactionTypeBet, BigDecimal payoutPercentage, TransactionBetStatus winStatus, TransactionBetStatus cancelStatus, TransactionBetStatus drawStatus, TransactionBetStatus loseStatus, TransactionStatus processedStatus, String winner, TransactionStatus lostStatus, Map<Integer, MobileUsers> mobileUsersCache, List<MobileTransactionHistory> mobileTransactionHistories) {
        int mobileUserId = transaction.getMobileUserId();
        BigDecimal amount = transaction.getTransactionAmount();

        MobileUsers mobileUsers = mobileUsersCache.computeIfAbsent(mobileUserId, id -> mobileUsersRepository.findById(id).orElseThrow());

        if (transaction.getTransactionTypeBetId().equals(transactionTypeBet)) {
            BigDecimal payOutAmount = amount.multiply(payoutPercentage).setScale(0, RoundingMode.CEILING);
            transaction.setTransactionBetStatusId(winStatus);
            transaction.setTransactionWonAmount(payOutAmount);
            transaction.setTransactionStatusId(processedStatus);

            mobileUsers.setMobileWalletAmount(mobileUsers.getMobileWalletAmount().add(payOutAmount));
            mobileTransactionHistories.add(createMobileTransactionHistory(transaction, mobileUserId, "Won In " + transaction.getTransactionTypeBetName() + " with Amount of : " + payOutAmount));
            _payOutAmount = payOutAmount;
        } else if (Objects.equals(winner, "CANCEL FIGHT")) {
            transaction.setTransactionBetStatusId(cancelStatus);
            transaction.setTransactionWonAmount(amount);
            transaction.setTransactionStatusId(processedStatus);

            mobileUsers.setMobileWalletAmount(mobileUsers.getMobileWalletAmount().add(amount));
            _payOutAmount = amount;
            mobileTransactionHistories.add(createMobileTransactionHistory(transaction, mobileUserId, transaction.getTransactionTypeBetName() + " Back Amount of : " + amount));
        } else if (Objects.equals(winner, "DRAW")) {
            transaction.setTransactionBetStatusId(drawStatus);
            transaction.setTransactionWonAmount(amount);
            transaction.setTransactionStatusId(processedStatus);

            mobileUsers.setMobileWalletAmount(mobileUsers.getMobileWalletAmount().add(amount));
            _payOutAmount = amount;
            mobileTransactionHistories.add(createMobileTransactionHistory(transaction, mobileUserId, transaction.getTransactionTypeBetName() + " Back Amount of : " + amount));
        } else {
            transaction.setTransactionBetStatusId(loseStatus);
            transaction.setTransactionStatusId(lostStatus);

            mobileTransactionHistories.add(createMobileTransactionHistory(transaction, mobileUserId,  transaction.getTransactionTypeBetName() + " Lose Amount of : " + amount));
        }
    }

    @Transactional
    public void redeclareWinner(Events eventId, int fightNumber, String winner){
        String beforeRedeclareWinner;
        Fights fight = findAllByEventIdAndFightNumber(eventId, fightNumber);

        beforeRedeclareWinner = fight.getFightWinner();
        if(beforeRedeclareWinner.equals("WALA") || beforeRedeclareWinner.equals("MERON")){
            reversedProfitPerfight(eventId, fightNumber);
            BigDecimal beforeWinningAmount = getWinningAmount(fight, beforeRedeclareWinner);
            BigDecimal beforeLosingAmount = getLosingAmount(fight, beforeRedeclareWinner);
            BigDecimal beforePayoutMultiplier = getPayoutMultiplierForWinner(fight, beforeRedeclareWinner);
            reverseComputePlasadaAndWinnerAmount(fight, eventId, beforeLosingAmount, beforePayoutMultiplier, beforeWinningAmount);
        }

        Status status = statusRepository.findById(5).orElseThrow();//redeclared status
        fight.setFightIsRedeclare(false);
        fight.setStatusId(status);
        fight.setFightWinner(winner);//redeclared Winner
        fightsRepository.save(fight);

        updateFightHistory(eventId, fightNumber, winner);

        TransactionTypeBet transactionTypeBet = getTransactionTypeBetForWinner(winner);
        BigDecimal payoutMultiplier = getPayoutMultiplierForWinner(fight, winner);

        if(winner.equals("WALA") || winner.equals("MERON")){
            BigDecimal winningAmount = getWinningAmount(fight, winner);
            BigDecimal losingAmount = getLosingAmount(fight, winner);
            computePlasadaAndWinnerAmount(fight, eventId, losingAmount, payoutMultiplier, winningAmount );
        }

        BigDecimal payoutPercentage = payoutMultiplier.divide(BigDecimal.valueOf(100));
        List<Transaction> transactions = transactionRepository.findAllByEventIdAndFightNumber(eventId, fightNumber);

        resetAllStatus(eventId,fightNumber);

        if (transactions != null && !transactions.isEmpty()) {
            processTransactions(transactions, transactionTypeBet, payoutPercentage, winner);
        }

        webSocketController.activateFightHistory();
        webSocketHandler.broadcastMessage(new TextMessage("updateFightStatus"));
    }

    private void updateFightHistory(Events eventId, int fightNumber, String winner){

        FightHistory fh = fightHistoryRepository.findByFightNumberAndEventId(fightNumber, eventId.getEventId());
        fh.setWinner(winner);

        fightHistoryRepository.save(fh);
    }

    public void resetAllStatus(Events eventId, int fightNumber){
        TransactionBetStatus transactionBetStatus = transactionBetStatusRepository.findById(1).orElseThrow();
        TransactionStatus transactionStatus = transactionStatusRepository.findById(1).orElseThrow();
        Fights fight = fightsRepository.findAllByEventIdAndFightNumber(eventId,fightNumber);
        //List<Transaction> transactions = transactionRepository.findAllByEventIdAndFightNumber(eventId, fightNumber);
        TransactionStatus claimedStatus = transactionStatusRepository.findById(4).orElseThrow();

        if (fight == null) {
            throw new IllegalArgumentException("No fight found for the given event ID and fight number");
        }

        List<Transaction> transactions = transactionRepository.findAllByEventIdAndFightNumber(eventId, fightNumber);

        // Check if transactions list is empty
        if (transactions.isEmpty()) {
            System.out.println("No transactions found for the given event ID and fight number");
            return; // Exit the method early
        }


        for(Transaction transaction : transactions){

            if(transaction.getTransactionStatusId().equals(claimedStatus)){

                if("MERON".equals(transaction.getTransactionTypeBetName())){
                    fight.setFightMeronAmount(fight.getFightMeronAmount().subtract(transaction.getTransactionWonAmount()));
                    transaction.setTransactionComment("Claimed before redeclaration of winner / Date and Time : "
                            + transaction.getTransactionClaimedAt() +
                            " with amount of " + transaction.getTransactionWonAmount() +
                            " Subtracting to total amount of MERON bets" );

                } else if("WALA".equals(transaction.getTransactionTypeBetName())) {
                    fight.setFightWalaAmount(fight.getFightWalaAmount().subtract(transaction.getTransactionWonAmount()));
                    transaction.setTransactionComment("Claimed before redeclaration of winner / Date and Time : " + transaction.getTransactionClaimedAt()
                            + " with amount of " + transaction.getTransactionWonAmount()
                            + " Subtracting to total amount of WALA bets" );
                }
            }

            if ("MOBILE".equals(transaction.getTransactionTypeName())) {
                MobileUsers mobileUser = mobileUsersRepository.findById(transaction.getMobileUserId()).orElseThrow();

                if(transaction.getTransactionWonAmount() != null) {
                    mobileUser.setMobileWalletAmount(mobileUser.getMobileWalletAmount().subtract(transaction.getTransactionWonAmount()));
                }

                mobileUsersRepository.save(mobileUser);
            }

            transaction.setTransactionBetStatusId(transactionBetStatus);
            transaction.setTransactionStatusId(transactionStatus);
            transaction.setTransactionWonAmount(BigDecimal.ZERO);
        }

        transactionRepository.saveAll(transactions);
        fightsRepository.save(fight);
        //payoutCalculationService.calculatePayout(fight);
    }

    private MobileTransactionHistory createMobileTransactionHistory(Transaction transaction, int mobileUserId, String description) {
        MobileTransactionHistory mobileTransactionHistory = new MobileTransactionHistory();
        mobileTransactionHistory.setMobileUsersId(mobileUserId);
        mobileTransactionHistory.setCreatedAt(new Date(System.currentTimeMillis()));
        mobileTransactionHistory.setTransactionId(transaction.getTransactionId());
        mobileTransactionHistory.setTransaction(description + " / Date of : " + mobileTransactionHistory.getCreatedAt());
        return mobileTransactionHistory;
    }


    public Optional<Fights> getActiveFight(Events activeEvent) {
        return activeEvent.getFights().stream()
                .filter(fight -> "ACTIVE".equals(fight.getFightStatusName()))
                .findFirst();
    }

    public Optional<Fights> getActiveFightWithoutEventId() {
        return fightsRepository.findAll().stream().filter(fights -> "ACTIVE".equals(fights.getFightStatusName())).findFirst();
    }

//    private void addEventTotalAmounts(Events eventId, BigDecimal totalMeron, BigDecimal totalWala) {
//
//        BigDecimal totalBetAmounts = totalMeron.add(totalWala);
//
//        EventTotalAmounts eventTotalAmounts = eventTotalAmountsRepository.findByEventId(eventId);
//        eventTotalAmounts.setTotalPlasada();
//        eventTotalAmounts.setTotalBetAmounts(eventTotalAmounts.getTotalBetAmounts().add(totalBetAmounts));
//        eventTotalAmounts.setTotalForWinnerAmounts();
//
//        eventTotalAmountsRepository.save(eventTotalAmounts);
//    }

    private BigDecimal getLosingAmount(Fights fight, String winner){
        return switch (winner) {
            case "MERON" -> fight.getFightWalaAmount();
            case "WALA" -> fight.getFightMeronAmount();
            default -> BigDecimal.ZERO;
        };
    }

    private BigDecimal getWinningAmount(Fights fight, String winner){
        return switch (winner) {
            case "MERON" -> fight.getFightMeronAmount();
            case "WALA" -> fight.getFightWalaAmount();
            default -> BigDecimal.ZERO;
        };
    }

    private void computePlasadaAndWinnerAmount(Fights fight, Events eventId, BigDecimal losingAmount, BigDecimal payoutWinner, BigDecimal winnerAmount){
        //TODO : For redeclaration
        BigDecimal payout = payoutWinner.subtract(BigDecimal.valueOf(100)); //payout winner
        BigDecimal _payout = payout.divide(BigDecimal.valueOf(100)); //minus 100%
        BigDecimal winningAmount = _payout.multiply(winnerAmount); //winner amount multiply sa payout
        BigDecimal profit;
        if(winningAmount.compareTo(losingAmount) > 0){
             profit = winningAmount.subtract(losingAmount);
        } else {
             profit = losingAmount.subtract(winningAmount);
        }

        int _eventId = eventId.getEventId();

        EventTotalAmounts eventTotalAmounts = eventTotalAmountsRepository.findByEventId(_eventId);
        if (eventTotalAmounts == null) {
            throw new IllegalStateException("EventTotalAmounts not found for eventId: " + eventId);
        }
        eventTotalAmounts.setTotalPlasada(eventTotalAmounts.getTotalPlasada().add(profit));
        eventTotalAmounts.setTotalForWinnerAmounts(eventTotalAmounts.getTotalForWinnerAmounts().add(winnerAmount.add(winningAmount)));
        eventTotalAmounts.setTotalBetAmounts(eventTotalAmounts.getTotalBetAmounts().add(winnerAmount.add(losingAmount)));
        eventTotalAmountsRepository.save(eventTotalAmounts);

        ProfitPerFight profitPerFight = new ProfitPerFight();
        profitPerFight.setEventId(_eventId);
        profitPerFight.setFightNumber(fight.getFightNumber());
        profitPerFight.setPlasada(fight.getCurrentPlasada());
        profitPerFight.setProfit(profit);
        profitPerFight.setTotalBets(winnerAmount.add(losingAmount));
        profitPerFight.setWinnersProfit(winnerAmount.add(winningAmount));
        profitPerFightRepository.save(profitPerFight);

    }

    private void reverseComputePlasadaAndWinnerAmount(Fights fight, Events eventId, BigDecimal losingAmount, BigDecimal payoutWinner, BigDecimal winnerAmount) {
        // Recalculate payout and winning amount
        BigDecimal payout = payoutWinner.subtract(BigDecimal.valueOf(100));
        BigDecimal _payout = payout.divide(BigDecimal.valueOf(100));
        BigDecimal winningAmount = _payout.multiply(winnerAmount);

        // Determine the profit (same calculation as in the original method)
        BigDecimal profit;
        if (winningAmount.compareTo(losingAmount) > 0) {
            profit = winningAmount.subtract(losingAmount);
        } else {
            profit = losingAmount.subtract(winningAmount);
        }

        int _eventId = eventId.getEventId();

        // Find the existing event total amounts
        EventTotalAmounts eventTotalAmounts = eventTotalAmountsRepository.findByEventId(_eventId);
        if (eventTotalAmounts == null) {
            throw new IllegalStateException("EventTotalAmounts not found for eventId: " + eventId);
        }

        // Reverse the operations
        eventTotalAmounts.setTotalPlasada(eventTotalAmounts.getTotalPlasada().subtract(profit));
        eventTotalAmounts.setTotalForWinnerAmounts(eventTotalAmounts.getTotalForWinnerAmounts().subtract(winnerAmount.add(winningAmount)));
        eventTotalAmounts.setTotalBetAmounts(eventTotalAmounts.getTotalBetAmounts().subtract(winnerAmount.add(losingAmount)));

        // Save the updated totals
        eventTotalAmountsRepository.save(eventTotalAmounts);
    }

    private void reversedProfitPerfight(Events eventId, int fightNumber){
        int _eventId = eventId.getEventId();
        ProfitPerFight profitPerFight = profitPerFightRepository.findByEventIdAndFightNumber(_eventId,fightNumber);
        profitPerFightRepository.delete(profitPerFight);
    }

}
