package iosolution.com.derby.controller;

import iosolution.com.derby.dto.EventFightDetails;
import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.Fights;
import iosolution.com.derby.service.EventsServices;
import iosolution.com.derby.service.FightsServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/teller")
public class TellerController {

    private static final Logger logger = LoggerFactory.getLogger(TellerController.class);

    @Autowired
    private EventsServices eventService;

    @Autowired
    private FightsServices fightsServices;

    @GetMapping("/active-event-details")
    public ResponseEntity<?> getActiveEventDetails() {
        try {
            Optional<Events> activeEventOptional = eventService.getActiveEvent();

            if (activeEventOptional.isPresent()) {
                Events activeEvent = activeEventOptional.get();
                Optional<Fights> activeFightOptional = fightsServices.getActiveFight(activeEvent);

                if (activeFightOptional.isPresent()) {
                    return ResponseEntity.ok(new EventFightDetails(activeEvent, activeFightOptional.get()));
                } else {
                    return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Active Fight Found");
                }
            } else {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Active Event Found");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal Server Error");
        }
    }

}
