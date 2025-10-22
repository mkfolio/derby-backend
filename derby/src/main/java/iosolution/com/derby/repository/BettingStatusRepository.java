package iosolution.com.derby.repository;

import iosolution.com.derby.entity.BettingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BettingStatusRepository extends JpaRepository<BettingStatus,Integer> {
}
