package iosolution.com.derby.service.reporting;

import iosolution.com.derby.entity.reporting.FightHistory;
import iosolution.com.derby.repository.reporting.FightHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FightHistoryServices {

    @Autowired
    private FightHistoryRepository fightHistoryRepository;

    public List<FightHistory> getFightHistoryByEventId(int eventId) {
        return fightHistoryRepository.findByEventId(eventId);
    }

}
