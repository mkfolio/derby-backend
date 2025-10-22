package iosolution.com.derby.controller.reporting;

import iosolution.com.derby.entity.reporting.FightHistory;
import iosolution.com.derby.service.reporting.FightHistoryServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fight-history")
public class FightHistoryController {

    @Autowired
    private FightHistoryServices fightHistoryService;

    @GetMapping("/{eventId}")
    public List<FightHistory> getFightHistory(@PathVariable int eventId) {
        return fightHistoryService.getFightHistoryByEventId(eventId);
    }
}
