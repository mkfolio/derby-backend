package iosolution.com.derby.controller;

import iosolution.com.derby.dto.EventDetails;
import iosolution.com.derby.dto.EventFightDTO;
import iosolution.com.derby.dto.EventFightDetails;
import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.Fights;
import iosolution.com.derby.repository.EventsRepository;
import iosolution.com.derby.service.EventsServices;
import iosolution.com.derby.service.FightsServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/events")
public class EventsController {

    @Autowired
    private EventsServices eventsServices;

    @Autowired
    private EventsRepository eventsRepository;

    @Autowired
    private FightsServices fightsServices;

    @GetMapping
    public List<Events> getAllEvents(){
        return eventsRepository.findAll();
    }

    @GetMapping("/eventData/{eventId}")
    public ResponseEntity<EventFightDTO> getEventData(@PathVariable int eventId){
        return eventsServices.getEventData(eventId);
    }

    @GetMapping("/{eventId}")
    public Optional<Events> getByEventId(@PathVariable int eventId){
        return eventsServices.findByEventId(eventId);
    }

    @Secured("ADMIN")
    @PostMapping("/create")
    public Events createEvent(@RequestBody Events events){
        return  eventsServices.createEvent(events);
    }

    @Secured("ADMIN")
    @PutMapping("/edit/{eventId}")
    public Events editEvents(@PathVariable int eventId, @RequestBody Events events){
        return eventsServices.updateEvents(eventId, events);
    }

    @DeleteMapping("/delete/event/{eventId}")
    public ResponseEntity<?> deleteEvent(@PathVariable int eventId) {
        eventsServices.deleteEvents(eventId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/updateStatus/{eventId}")
    public Events updateEventStatus(@PathVariable int eventId, @RequestBody String eventStatusName){
        return eventsServices.updateEventStatus(eventId,eventStatusName);
    }

    @PutMapping("/closeEvent/{eventId}")
    public void closeEvent(@PathVariable int eventId){
        eventsServices.closeEvent(eventId);
    }

    @GetMapping("/status/active")
    public ResponseEntity<?> activeEvent() {
        Optional<Events> activeEventOptional = eventsServices.getActiveEvent();

        if (activeEventOptional.isPresent()) {
            Events activeEvent = activeEventOptional.get();
            return ResponseEntity.ok(new EventDetails(activeEvent));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No active event found");
        }
    }




}
