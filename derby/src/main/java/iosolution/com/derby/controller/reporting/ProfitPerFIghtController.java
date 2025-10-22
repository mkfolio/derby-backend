package iosolution.com.derby.controller.reporting;

import iosolution.com.derby.entity.reporting.ProfitPerFight;
import iosolution.com.derby.service.reporting.ProfitPerFIghtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/profitPerFight")
public class ProfitPerFIghtController {

    @Autowired
    private ProfitPerFIghtService profitPerFIghtService;


    @GetMapping("/{eventId}")
    public List<ProfitPerFight> findAllByEventId(@PathVariable int eventId){
        return profitPerFIghtService.findAllByEventId(eventId);
    }

}
