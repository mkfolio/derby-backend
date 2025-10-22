package iosolution.com.derby.controller;

import iosolution.com.derby.dto.FightDetails;
import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.Fights;
import iosolution.com.derby.service.FightsServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/fights")
public class FightsController {

    @Autowired
    private FightsServices fightsServices;

    @GetMapping("/event/{eventId}")
    public List<Fights> getByFightEventsId(@PathVariable Events eventId){
        return fightsServices.findByEventId(eventId);
    }

    @PostMapping("/generate/{eventId}/{numberOfFights}")
    public void generateFights(@PathVariable int eventId, @PathVariable int numberOfFights){
        fightsServices.generateFights(eventId,numberOfFights);
    }

    @PostMapping("/changeStatus/{eventId}/{fightNumber}")
    public void updateFightStatus(@PathVariable Events eventId, @PathVariable int fightNumber){
        fightsServices.updateFightStatus(eventId, fightNumber);
    }

    @PostMapping("/declareWinner/{eventId}/{fightNumber}")
    public void declareWinner(@PathVariable Events eventId, @PathVariable int fightNumber, @RequestBody String winner){
        fightsServices.declareWinner(eventId, fightNumber, winner);
    }

    @PostMapping("/redeclareWinner/{eventId}/{fightNumber}")
    public void redeclareWinner(@PathVariable Events eventId, @PathVariable int fightNumber, @RequestBody String betStatus){
        fightsServices.redeclareWinner(eventId, fightNumber, betStatus);
    }

    @PostMapping("changeBetStatus/{eventId}/{fightNumber}")
    public void updateFightBetStatus(@PathVariable Events eventId, @PathVariable int fightNumber, @RequestBody String betStatus){
        fightsServices.updateFightBetStatus(eventId,fightNumber,betStatus);
    }

    @GetMapping("/status/active/fight")
    public ResponseEntity<?> getActiveFight() {
        Optional<Fights> activeFightOptional = fightsServices.getActiveFightWithoutEventId();

        if (activeFightOptional.isPresent()) {
            Fights activeFight = activeFightOptional.get();
            return ResponseEntity.ok(new FightDetails(activeFight));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No active fight found");
        }
    }

}
