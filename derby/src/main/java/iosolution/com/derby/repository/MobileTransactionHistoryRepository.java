package iosolution.com.derby.repository;

import iosolution.com.derby.entity.reporting.MobileTransactionHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MobileTransactionHistoryRepository extends JpaRepository<MobileTransactionHistory, Integer> {
    Page<MobileTransactionHistory> findAllByMobileUsersIdOrderByIdDesc(int mobileUsersId, Pageable pageable);
}
