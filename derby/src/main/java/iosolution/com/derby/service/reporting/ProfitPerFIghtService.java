package iosolution.com.derby.service.reporting;

import iosolution.com.derby.entity.reporting.ProfitPerFight;
import iosolution.com.derby.repository.reporting.ProfitPerFightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfitPerFIghtService {

    @Autowired
    private ProfitPerFightRepository profitPerFightRepository;

    public List<ProfitPerFight> findAllByEventId(int EventId){
        return profitPerFightRepository.findAllByEventIdOrderByFightNumberAsc(EventId);
    }

}
