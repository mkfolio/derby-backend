package iosolution.com.derby.controller.reporting;

import iosolution.com.derby.entity.reporting.EventTotalAmounts;
import iosolution.com.derby.service.reporting.EventTotalAmountsServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eventTotalAmounts")
public class EventTotalAmountsController {

    @Autowired
    private EventTotalAmountsServices eventTotalAmountsServices;

    @GetMapping("/{eventId}")
    public EventTotalAmounts findByEventId(@PathVariable int eventId){
        return eventTotalAmountsServices.findByEventId(eventId);
    }
}
