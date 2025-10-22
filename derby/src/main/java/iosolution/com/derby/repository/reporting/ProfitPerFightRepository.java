package iosolution.com.derby.repository.reporting;

import iosolution.com.derby.entity.reporting.ProfitPerFight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProfitPerFightRepository extends JpaRepository<ProfitPerFight, Integer> {

    ProfitPerFight findByEventId(int eventId);
    List<ProfitPerFight> findAllByEventIdOrderByFightNumberAsc(int eventId);
    ProfitPerFight findByEventIdAndFightNumber(int eventId, int fightNumber);
    void deleteByEventId(int eventId);
}
