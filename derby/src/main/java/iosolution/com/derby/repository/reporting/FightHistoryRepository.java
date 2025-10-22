package iosolution.com.derby.repository.reporting;

import iosolution.com.derby.entity.reporting.FightHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FightHistoryRepository extends JpaRepository<FightHistory, Integer> {
    void deleteByEventId(int eventId);
    List<FightHistory> findByEventId(int eventId);
    FightHistory findByFightNumberAndEventId(int fightNumber, int eventId);
}
