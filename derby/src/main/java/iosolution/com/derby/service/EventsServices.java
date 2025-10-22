package iosolution.com.derby.service;

import iosolution.com.derby.dto.EventFightDTO;
import iosolution.com.derby.entity.BettingStatus;
import iosolution.com.derby.entity.reporting.EventTotalAmounts;
import iosolution.com.derby.entity.Fights;
import iosolution.com.derby.entity.Status;
import iosolution.com.derby.entity.Events;
import iosolution.com.derby.repository.*;
import iosolution.com.derby.repository.reporting.FightHistoryRepository;
import iosolution.com.derby.repository.reporting.ProfitPerFightRepository;
import iosolution.com.derby.repository.reporting.TellerTransactionsRepository;
import iosolution.com.derby.websocket.MyWebSocketHandler;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class EventsServices {

    @Autowired
    private EventsRepository eventsRepository;

    @Autowired
    private StatusRepository statusRepository;

    @Autowired
    private FightsRepository fightsRepository;

    @Autowired
    private FightHistoryRepository fightHistoryRepository;

    @Autowired
    private MyWebSocketHandler myWebSocketHandler;

    @Autowired
    private FightsServices fightsServices;

    @Autowired
    private EventTotalAmountsRepository eventTotalAmountsRepository;

    @Autowired
    private ProfitPerFightRepository profitPerFightRepository;

    @Autowired
    private TellerTransactionsRepository tellerTransactionsRepository;

    @Autowired
    private BettingStatusRepository bettingStatusRepository;


    public Events createEvent(Events events) {

        Status status = statusRepository.findById(1).orElseThrow();

        events.setStatusId(status);

        Events savedEvent = eventsRepository.save(events);

        int eventId = savedEvent.getEventId();

        EventTotalAmounts eventTotalAmounts = new EventTotalAmounts();
        eventTotalAmounts.setEventId(eventId);
        eventTotalAmounts.setTotalForWinnerAmounts(new BigDecimal(0));
        eventTotalAmounts.setTotalBetAmounts(new BigDecimal(0));
        eventTotalAmounts.setTotalPlasada(new BigDecimal(0));
        eventTotalAmountsRepository.save(eventTotalAmounts);

        return savedEvent;
    }

    @Transactional
    public Events updateEvents(int eventId, Events eventsDetails){
        Events events = eventsRepository.findById(eventId).orElseThrow();

        int oldFightCount = fightsRepository.countByEventId_EventId(eventId);
        int newFightCount = eventsDetails.getEventNumberOfFights();

        events.setEventName(eventsDetails.getEventName());
        events.setEventSchedule(eventsDetails.getEventSchedule());
        events.setEventNumberOfFights(eventsDetails.getEventNumberOfFights());

        if (newFightCount < oldFightCount) {
            fightsRepository.deleteByEventId_EventIdAndFightNumberGreaterThan(
                    eventId, newFightCount
            );
        }

        if (newFightCount > oldFightCount) {
            addNewFights(events, oldFightCount, newFightCount);
        }

        return eventsRepository.save(events);
    }

    private void addNewFights(Events events, int oldFightCount, int newFightCount) {
        List<Fights> fightsList = new ArrayList<>();
        BigDecimal zero = BigDecimal.ZERO;

        BettingStatus bettingStatus = bettingStatusRepository.findById(3)
                .orElseThrow(() -> new RuntimeException("BettingStatus not found"));
        Status statusId = statusRepository.findById(1)
                .orElseThrow(() -> new RuntimeException("Status not found"));

        for (int i = oldFightCount + 1; i <= newFightCount; i++) {
            Fights fight = new Fights();
            fight.setEventId(events);
            fight.setFightNumber(i);
            fight.setBettingStatusId(bettingStatus);
            fight.setStatusId(statusId);
            fight.setFightIsRedeclare(false);
            fight.setFightMeronAmount(zero);
            fight.setFightMeronPayout(zero);
            fight.setFightWalaAmount(zero);
            fight.setFightWalaPayout(zero);
            fight.setFightWinner(null);
            fightsList.add(fight);
        }

        fightsRepository.saveAll(fightsList);
    }

    @Transactional
    public void deleteEvents(int eventId){
        Events events = eventsRepository.findById(eventId).orElseThrow();

        eventsRepository.delete(events);
        fightsRepository.deleteByEventId(events);
        fightHistoryRepository.deleteByEventId(eventId);
        tellerTransactionsRepository.deleteByEventId(eventId);
        profitPerFightRepository.deleteByEventId(eventId);
        eventTotalAmountsRepository.deleteByEventId(eventId);

    }

    public Optional<Events> findByEventId(int eventId){
        return eventsRepository.findById(eventId);
    }

    public ResponseEntity<EventFightDTO> getEventData(int eventId){
        Optional<Events> event = findByEventId(eventId);

        if(event.isEmpty()){
            return ResponseEntity.notFound().build();
        }

        EventFightDTO eventFightDTO = new EventFightDTO();
        eventFightDTO.setEventId(event.get().getEventId());
        eventFightDTO.setFights(event.get().getFights());

        return ResponseEntity.ok(eventFightDTO);

    }

    public Events updateEventStatus(int eventsId, String eventStatusName ){

        int eventStatusId = 0;

        if(Objects.equals(eventStatusName, "INACTIVE")){
            eventStatusId = 2;
        }

        Events events = eventsRepository.findById(eventsId).orElseThrow();
        Status status = statusRepository.findById(eventStatusId).orElseThrow();

        events.setStatusId(status);
        Events updatedEvent = eventsRepository.save(events);

        myWebSocketHandler.broadcastMessage(new TextMessage("updateEventStatus"));

        return updatedEvent;
    }

    public void closeEvent(int eventId){
        Events events = eventsRepository.findById(eventId).orElseThrow();
        Status status = statusRepository.findById(3).orElseThrow();

        Optional<Fights> fight = fightsServices.getActiveFight(eventsRepository.findById(eventId).orElseThrow());

        if(fight.isPresent()){

            Fights activeFight = fight.get();
            activeFight.setFightWinner("CANCEL FIGHT");
            activeFight.setStatusId(status);

            fightsRepository.save(activeFight);
        }

        events.setStatusId(status);

        eventsRepository.save(events);
        myWebSocketHandler.broadcastMessage(new TextMessage("closingEvent"));
    }

    public Optional<Events> getActiveEvent() {
        return eventsRepository.findAll().stream()
                .filter(event -> "ACTIVE".equals(event.getEventStatusName()))
                .findFirst();
    }

}
