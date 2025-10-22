package iosolution.com.derby.repository;

import iosolution.com.derby.entity.reporting.EventTotalAmounts;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventTotalAmountsRepository extends JpaRepository<EventTotalAmounts, Integer> {

    EventTotalAmounts findByEventId(int eventId);
    void deleteByEventId(int eventId);

}
