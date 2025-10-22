package iosolution.com.derby.service.reporting;

import iosolution.com.derby.entity.reporting.EventTotalAmounts;
import iosolution.com.derby.repository.EventTotalAmountsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EventTotalAmountsServices {

    @Autowired
    private EventTotalAmountsRepository eventTotalAmountsRepository;

    public EventTotalAmounts findByEventId(int eventId){
        return eventTotalAmountsRepository.findByEventId(eventId);
    }

}
